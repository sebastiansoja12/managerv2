package com.warehouse.eventoutbox.outbox.application.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.springframework.transaction.support.TransactionOperations;

import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxDeadLetterPort;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxEventRepository;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxEventSenderServicePort;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxPublicationMetrics;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxRelayLock;
import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxSendFailureClassifier;
import com.warehouse.eventoutbox.outbox.domain.model.OutboxEvent;
import com.warehouse.eventoutbox.outbox.domain.service.OutboxRetryPolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxEventRepository repository;
    private final OutboxRelayLock relayLock;
    private final OutboxEventSenderServicePort sender;
    private final OutboxDeadLetterPort deadLetter;
    private final OutboxRetryPolicy retryPolicy;
    private final OutboxSendFailureClassifier failureClassifier;
    private final OutboxPublicationMetrics metrics;
    private final TransactionOperations transactionOperations;
    private final Executor sendExecutor;
    private final Clock clock;
    private final int batchSize;
    private final Duration sendTimeout;

    public OutboxRelay(final OutboxEventRepository repository,
                       final OutboxRelayLock relayLock,
                       final OutboxEventSenderServicePort sender,
                       final OutboxDeadLetterPort deadLetter,
                       final OutboxRetryPolicy retryPolicy,
                       final OutboxSendFailureClassifier failureClassifier,
                       final OutboxPublicationMetrics metrics,
                       final TransactionOperations transactionOperations,
                       final Executor sendExecutor,
                       final Clock clock,
                       final int batchSize,
                       final Duration sendTimeout) {
        this.repository = repository;
        this.relayLock = relayLock;
        this.sender = sender;
        this.deadLetter = deadLetter;
        this.retryPolicy = retryPolicy;
        this.failureClassifier = failureClassifier;
        this.metrics = metrics;
        this.transactionOperations = transactionOperations;
        this.sendExecutor = sendExecutor;
        this.clock = clock;
        this.batchSize = batchSize;
        this.sendTimeout = sendTimeout;
    }

    public void publishPending() {
        int processed;
        do {
            processed = publishBatch();
        } while (processed == this.batchSize);
    }

    public int publishBatch() {
        final Claim claim = this.transactionOperations.execute(status -> claim());
        if (claim == null || claim.events().isEmpty()) {
            return 0;
        }
        final Map<String, List<OutboxEvent>> eventsByOrderingKey = claim.events().stream()
                .collect(Collectors.groupingBy(OutboxEvent::orderingKey, LinkedHashMap::new, Collectors.toList()));
        final List<CompletableFuture<PublicationResult>> results = eventsByOrderingKey.values().stream()
                .map(this::sendInOrder)
                .toList();
        CompletableFuture.allOf(results.toArray(CompletableFuture[]::new)).join();
        this.transactionOperations.executeWithoutResult(status -> complete(claim, results));
        return claim.events().size();
    }

    private Claim claim() {
        if (!this.relayLock.tryAcquire()) {
            return Claim.none();
        }
        final Instant now = this.clock.instant();
        final List<OutboxEvent> events = this.repository.findPublishable(now, this.batchSize);
        if (events.isEmpty()) {
            return Claim.none();
        }
        final Instant leaseUntil = leaseUntil(now, events);
        events.forEach(event -> event.claim(leaseUntil));
        this.repository.saveAll(events);
        return new Claim(events, leaseUntil);
    }

    private Instant leaseUntil(final Instant now, final List<OutboxEvent> events) {
        final long longestChain = events.stream()
                .collect(Collectors.groupingBy(OutboxEvent::orderingKey, Collectors.counting()))
                .values().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(1L);
        return now.plus(this.sendTimeout.multipliedBy(longestChain + 1)).truncatedTo(ChronoUnit.MILLIS);
    }

    private void complete(final Claim claim, final List<CompletableFuture<PublicationResult>> results) {
        final Instant now = this.clock.instant();
        final List<OutboxEvent> changed = new ArrayList<>();
        results.stream().map(CompletableFuture::join).forEach(result -> {
            result.published().forEach(event -> {
                event.markPublished(now);
                changed.add(event);
            });
            result.failure().ifPresent(failure -> {
                registerFailure(failure, now);
                changed.add(failure.event());
            });
        });
        final List<OutboxEvent> saved = this.repository.saveClaimed(changed, claim.leaseUntil());
        if (saved.size() < changed.size()) {
            log.warn("[outbox] {} of {} events lost their claim before completion and will be retried",
                    changed.size() - saved.size(), changed.size());
        }
        saved.forEach(this::record);
        saved.stream().filter(OutboxEvent::isDead).forEach(this.deadLetter::publish);
    }

    private void registerFailure(final PublicationFailure failure, final Instant now) {
        if (this.failureClassifier.isTransient(failure.exception())) {
            failure.event().registerTransientFailure(this.retryPolicy, errorMessage(failure.exception()), now);
            return;
        }
        failure.event().registerFailedAttempt(this.retryPolicy, errorMessage(failure.exception()), now);
    }

    private void record(final OutboxEvent event) {
        if (event.getPublishedAt() != null) {
            recordPublished(event);
            return;
        }
        recordFailure(event);
    }

    private CompletableFuture<PublicationResult> sendInOrder(final List<OutboxEvent> orderedEvents) {
        CompletableFuture<PublicationResult> chain = CompletableFuture.completedFuture(PublicationResult.empty());
        for (final OutboxEvent event : orderedEvents) {
            chain = chain.thenComposeAsync(result -> result.failure().isPresent()
                    ? CompletableFuture.completedFuture(result)
                    : send(event, result), this.sendExecutor);
        }
        return chain;
    }

    private CompletableFuture<PublicationResult> send(final OutboxEvent event, final PublicationResult result) {
        return sendToBroker(event)
                .orTimeout(this.sendTimeout.toMillis(), TimeUnit.MILLISECONDS)
                .handle((ignored, exception) -> exception == null
                        ? result.withPublished(event)
                        : result.withFailure(new PublicationFailure(event, unwrap(exception))));
    }

    private CompletableFuture<Void> sendToBroker(final OutboxEvent event) {
        try {
            return this.sender.send(event);
        } catch (final RuntimeException exception) {
            return CompletableFuture.failedFuture(exception);
        }
    }

    private void recordPublished(final OutboxEvent event) {
        this.metrics.published(event);
        log.debug("[outbox] published eventId={} type={} topic={} key={}",
                event.getEventId().value(), event.getEventType(), event.getTopic(), event.getMessageKey());
    }

    private void recordFailure(final OutboxEvent event) {
        if (event.isDead()) {
            this.metrics.dead(event);
            log.error("[outbox] dead eventId={} type={} topic={} key={} attempt={} error={}",
                    event.getEventId().value(), event.getEventType(), event.getTopic(), event.getMessageKey(),
                    event.getAttemptCount(), event.getLastError());
            return;
        }
        this.metrics.retryScheduled(event);
        log.warn("[outbox] failed eventId={} type={} topic={} key={} attempt={} nextAttemptAt={} error={}",
                event.getEventId().value(), event.getEventType(), event.getTopic(), event.getMessageKey(),
                event.getAttemptCount(), event.getNextAttemptAt(), event.getLastError());
    }

    private Throwable unwrap(final Throwable exception) {
        return exception instanceof CompletionException && exception.getCause() != null
                ? exception.getCause()
                : exception;
    }

    private String errorMessage(final Throwable exception) {
        return exception.getMessage() == null
                ? exception.getClass().getName()
                : exception.getClass().getName() + ": " + exception.getMessage();
    }

    private record Claim(List<OutboxEvent> events, Instant leaseUntil) {

        private static Claim none() {
            return new Claim(List.of(), null);
        }
    }

    private record PublicationFailure(OutboxEvent event, Throwable exception) {
    }

    private record PublicationResult(List<OutboxEvent> published, Optional<PublicationFailure> failure) {

        private static PublicationResult empty() {
            return new PublicationResult(List.of(), Optional.empty());
        }

        private PublicationResult withPublished(final OutboxEvent event) {
            final List<OutboxEvent> events = new ArrayList<>(this.published);
            events.add(event);
            return new PublicationResult(List.copyOf(events), Optional.empty());
        }

        private PublicationResult withFailure(final PublicationFailure publicationFailure) {
            return new PublicationResult(this.published, Optional.of(publicationFailure));
        }
    }
}
