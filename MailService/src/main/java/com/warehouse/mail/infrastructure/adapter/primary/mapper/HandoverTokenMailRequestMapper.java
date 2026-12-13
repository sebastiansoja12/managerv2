package com.warehouse.mail.infrastructure.adapter.primary.mapper;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.warehouse.mail.domain.model.MailRequest;
import com.warehouse.mail.domain.vo.EmailAddress;
import com.warehouse.mail.infrastructure.adapter.primary.kafka.event.HandoverTokenIssuedIntegrationEvent;

public class HandoverTokenMailRequestMapper {

    private static final String TEMPLATE_KEY = "shipment.handover.code";
    private static final DateTimeFormatter VALID_UNTIL_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.of("Europe/Warsaw"));

    private final MailLocaleResolver mailLocaleResolver;

    public HandoverTokenMailRequestMapper(final MailLocaleResolver mailLocaleResolver) {
        this.mailLocaleResolver = mailLocaleResolver;
    }

    public List<MailRequest> map(final HandoverTokenIssuedIntegrationEvent event) {
        return EmailAddress.parse(event.recipientEmail())
                .map(recipient -> new MailRequest(TEMPLATE_KEY,
                        mailLocaleResolver.forCountry(event.recipientCountryCode()), recipient, Map.of(
                        "trackingNumber", event.trackingNumber().value(),
                        "code", event.code(),
                        "validUntil", VALID_UNTIL_FORMAT.format(event.expiresAt()),
                        "firstName", Objects.toString(event.recipientFirstName(), ""))))
                .map(List::of)
                .orElse(List.of());
    }
}
