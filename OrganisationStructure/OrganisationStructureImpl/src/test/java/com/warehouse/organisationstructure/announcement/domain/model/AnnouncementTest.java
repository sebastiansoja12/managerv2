package com.warehouse.organisationstructure.announcement.domain.model;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementStatus;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementAudience;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementState;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnnouncementTest {

    private static final Instant NOW = Instant.parse("2026-10-17T10:00:00Z");

    private final AnnouncementFactory factory = new AnnouncementFactory(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldResolveStatusFromValidityWindow() {
        final Announcement announcement = announcement(NOW.plusSeconds(3600), NOW.plusSeconds(7200), Set.of(), Set.of());

        assertThat(announcement.statusAt(NOW)).isEqualTo(AnnouncementStatus.SCHEDULED);
        assertThat(announcement.statusAt(NOW.plusSeconds(3600))).isEqualTo(AnnouncementStatus.ACTIVE);
        assertThat(announcement.statusAt(NOW.plusSeconds(7200))).isEqualTo(AnnouncementStatus.EXPIRED);
    }

    @Test
    void shouldShowGlobalAnnouncementToEveryone() {
        final Announcement announcement = announcement(null, null, Set.of(), Set.of());

        assertThat(announcement.isGlobal()).isTrue();
        assertThat(announcement.isVisibleTo(audience(20L, "USER"), NOW)).isTrue();
    }

    @Test
    void shouldShowTargetedAnnouncementOnlyToMatchingOperatorAndRole() {
        final Announcement announcement = announcement(null, null, Set.of(OperatorId.of(20L)),
                Set.of("ADMIN", "SUPERADMIN"));

        assertThat(announcement.isVisibleTo(audience(20L, "ADMIN"), NOW)).isTrue();
        assertThat(announcement.isVisibleTo(audience(20L, "USER"), NOW)).isFalse();
        assertThat(announcement.isVisibleTo(audience(21L, "ADMIN"), NOW)).isFalse();
    }

    @Test
    void shouldShowEveryActiveAnnouncementToPlatformOwner() {
        final Announcement announcement = announcement(null, null, Set.of(OperatorId.of(20L)), Set.of("ADMIN"));

        assertThat(announcement.isVisibleTo(null, NOW)).isTrue();
    }

    @Test
    void shouldNotShowExpiredAnnouncement() {
        final Announcement announcement = announcement(null, NOW.minusSeconds(1), Set.of(), Set.of());

        assertThat(announcement.isVisibleTo(audience(20L, "USER"), NOW)).isFalse();
    }

    @Test
    void shouldRejectInvertedValidityWindow() {
        assertThrows(IllegalArgumentException.class,
                () -> announcement(NOW.plusSeconds(10), NOW, Set.of(), Set.of()));
    }

    @Test
    void shouldRejectUnknownRole() {
        assertThrows(IllegalArgumentException.class,
                () -> announcement(null, null, Set.of(), Set.of("PLATFORM_OWNER")));
    }

    @Test
    void shouldRejectNonPositiveTargetOperator() {
        assertThrows(IllegalArgumentException.class,
                () -> announcement(null, null, Set.of(OperatorId.of(0L)), Set.of()));
    }

    @Test
    void shouldKeepAuthorAndCreationDateOnRevision() {
        final Announcement announcement = announcement(null, null, Set.of(), Set.of());

        announcement.revise(new AnnouncementDraft(null, "Nowa treść", AnnouncementSeverity.CRITICAL, null, null,
                Set.of(), Set.of()), NOW.plusSeconds(60));

        final AnnouncementState state = announcement.state();
        assertThat(state.createdBy()).isEqualTo("owner");
        assertThat(state.createdAt()).isEqualTo(NOW);
        assertThat(state.updatedAt()).isEqualTo(NOW.plusSeconds(60));
        assertThat(state.severity()).isEqualTo(AnnouncementSeverity.CRITICAL);
        assertThat(state.message()).isEqualTo("Nowa treść");
    }

    @Test
    void shouldLeaveAnnouncementUntouchedWhenRevisionIsInvalid() {
        final Announcement announcement = announcement(null, null, Set.of(), Set.of());

        assertThrows(IllegalArgumentException.class, () -> announcement.revise(new AnnouncementDraft(null, "  ",
                AnnouncementSeverity.CRITICAL, null, null, Set.of(), Set.of()), NOW.plusSeconds(60)));

        assertThat(announcement.state().message()).isEqualTo("Planowany przestój systemu");
        assertThat(announcement.state().updatedAt()).isEqualTo(NOW);
    }

    private AnnouncementAudience audience(final Long operatorId, final String role) {
        return new AnnouncementAudience(OperatorId.of(operatorId), role);
    }

    private Announcement announcement(final Instant validFrom,
                                      final Instant validTo,
                                      final Set<OperatorId> operators,
                                      final Set<String> roles) {
        return factory.create(new AnnouncementDraft("Przestój", "Planowany przestój systemu",
                AnnouncementSeverity.WARNING, validFrom, validTo, operators, roles), "owner");
    }
}
