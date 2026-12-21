package com.warehouse.organisationstructure.announcement.application.port.primary;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.PublishAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.ReviseAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.result.AnnouncementResult;
import com.warehouse.organisationstructure.announcement.application.port.secondary.AnnouncementAudienceServicePort;
import com.warehouse.organisationstructure.announcement.application.port.secondary.AnnouncementRepository;
import com.warehouse.organisationstructure.announcement.application.service.AnnouncementResultAssembler;
import com.warehouse.organisationstructure.announcement.application.service.AnnouncementServiceImpl;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementStatus;
import com.warehouse.organisationstructure.announcement.domain.exception.AnnouncementNotFoundException;
import com.warehouse.organisationstructure.announcement.domain.model.Announcement;
import com.warehouse.organisationstructure.announcement.domain.model.AnnouncementFactory;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementAudience;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementState;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnnouncementPortImplTest {

    private static final Instant NOW = Instant.parse("2026-10-17T10:00:00Z");

    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private final InMemoryAnnouncementRepository repository = new InMemoryAnnouncementRepository();

    private final FakeAudience audience = new FakeAudience();

    private final AnnouncementPort port = new AnnouncementPortImpl(new AnnouncementServiceImpl(repository, CLOCK),
            new AnnouncementFactory(CLOCK), audience, new AnnouncementResultAssembler(CLOCK));

    @Test
    void shouldStoreAuthorOfNewAnnouncement() {
        final AnnouncementResult announcement = publish("Aktualizacja", AnnouncementSeverity.INFO, Set.of());

        assertThat(announcement.announcementId()).isNotNull();
        assertThat(announcement.createdBy()).isEqualTo("owner");
        assertThat(announcement.status()).isEqualTo(AnnouncementStatus.ACTIVE);
    }

    @Test
    void shouldReturnOnlyAnnouncementsVisibleToCurrentUserOrderedBySeverity() {
        publish("Informacja", AnnouncementSeverity.INFO, Set.of());
        publish("Awaria", AnnouncementSeverity.CRITICAL, Set.of());
        publish("Inny operator", AnnouncementSeverity.CRITICAL, Set.of(OperatorId.of(99L)));
        audience.audience = Optional.of(new AnnouncementAudience(OperatorId.of(20L), "USER"));

        final List<AnnouncementResult> visible = port.findVisible();

        assertThat(visible).extracting(AnnouncementResult::message).containsExactly("Awaria", "Informacja");
        assertThat(port.findActive()).map(AnnouncementResult::message).contains("Awaria");
    }

    @Test
    void shouldReviseExistingAnnouncement() {
        final AnnouncementResult announcement = publish("Stara treść", AnnouncementSeverity.INFO, Set.of());

        final AnnouncementResult revised = port.revise(new ReviseAnnouncementCommand(announcement.announcementId(),
                draft("Nowa treść", AnnouncementSeverity.WARNING, Set.of(OperatorId.of(20L)))));

        assertThat(revised.announcementId()).isEqualTo(announcement.announcementId());
        assertThat(revised.targetOperatorIds()).containsExactly(OperatorId.of(20L));
        assertThat(repository.findById(announcement.announcementId()).orElseThrow().state().message())
                .isEqualTo("Nowa treść");
    }

    @Test
    void shouldFailWhenRevisingOrDeletingUnknownAnnouncement() {
        final AnnouncementId unknown = AnnouncementId.of(5L);
        final ReviseAnnouncementCommand command = new ReviseAnnouncementCommand(unknown,
                draft("x", AnnouncementSeverity.INFO, Set.of()));

        assertThrows(AnnouncementNotFoundException.class, () -> port.revise(command));
        assertThrows(AnnouncementNotFoundException.class, () -> port.delete(unknown));
    }

    @Test
    void shouldDeleteAnnouncement() {
        final AnnouncementResult announcement = publish("Do usunięcia", AnnouncementSeverity.INFO, Set.of());

        port.delete(announcement.announcementId());

        assertThat(port.findAll()).isEmpty();
    }

    private AnnouncementResult publish(final String message,
                                       final AnnouncementSeverity severity,
                                       final Set<OperatorId> operators) {
        return port.publish(new PublishAnnouncementCommand(draft(message, severity, operators)));
    }

    private AnnouncementDraft draft(final String message,
                                    final AnnouncementSeverity severity,
                                    final Set<OperatorId> operators) {
        return new AnnouncementDraft(null, message, severity, null, null, operators, Set.of());
    }

    private static final class FakeAudience implements AnnouncementAudienceServicePort {

        private Optional<AnnouncementAudience> audience = Optional.empty();

        @Override
        public Optional<AnnouncementAudience> currentAudience() {
            return audience;
        }

        @Override
        public String currentAuthor() {
            return "owner";
        }
    }

    private static final class InMemoryAnnouncementRepository implements AnnouncementRepository {

        private final Map<AnnouncementId, AnnouncementState> announcements = new LinkedHashMap<>();

        private long sequence;

        @Override
        public List<Announcement> findAll() {
            return new ArrayList<>(announcements.values()).stream().map(Announcement::rehydrate).toList();
        }

        @Override
        public Optional<Announcement> findById(final AnnouncementId announcementId) {
            return Optional.ofNullable(announcements.get(announcementId)).map(Announcement::rehydrate);
        }

        @Override
        public Announcement save(final Announcement announcement) {
            final AnnouncementState state = announcement.state();
            final AnnouncementId id = state.announcementId() != null ? state.announcementId()
                    : AnnouncementId.of(++sequence);
            final AnnouncementState stored = new AnnouncementState(id, state.title(), state.message(),
                    state.severity(), state.validFrom(), state.validTo(), state.targetOperatorIds(),
                    state.targetRoles(), state.createdBy(), state.createdAt(), state.updatedAt());
            announcements.put(id, stored);
            return Announcement.rehydrate(stored);
        }

        @Override
        public void delete(final AnnouncementId announcementId) {
            announcements.remove(announcementId);
        }
    }
}
