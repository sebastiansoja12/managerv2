package com.warehouse.organisationstructure.announcement.domain.model;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementFailureReason;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementStatus;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementAudience;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementState;

import java.time.Instant;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class Announcement {

    public static final int MAX_TITLE_LENGTH = 200;

    public static final int MAX_MESSAGE_LENGTH = 2000;

    public static final Set<String> SUPPORTED_ROLES = Set.of("USER", "SUPPLIER", "WAREHOUSE", "MANAGER", "ADMIN", "SUPERADMIN");

    public static final Comparator<Announcement> NEWEST_FIRST = Comparator
            .comparing((Announcement announcement) -> announcement.updatedAt, Comparator.reverseOrder());

    public static final Comparator<Announcement> MOST_URGENT_FIRST = Comparator
            .comparing((Announcement announcement) -> announcement.severity.priority())
            .reversed()
            .thenComparing(NEWEST_FIRST);

    private final AnnouncementId announcementId;

    private final String createdBy;

    private final Instant createdAt;

    private String title;

    private String message;

    private AnnouncementSeverity severity;

    private Instant validFrom;

    private Instant validTo;

    private Set<OperatorId> targetOperatorIds;

    private Set<String> targetRoles;

    private Instant updatedAt;

    private Announcement(final AnnouncementState state) {
        this.announcementId = state.announcementId();
        this.createdBy = state.createdBy();
        this.createdAt = Objects.requireNonNull(state.createdAt(), AnnouncementFailureReason.CREATED_AT_REQUIRED.message());
        applyContent(new AnnouncementDraft(state.title(), state.message(), state.severity(), state.validFrom(),
                state.validTo(), state.targetOperatorIds(), state.targetRoles()), state.updatedAt());
    }

    static Announcement publish(final AnnouncementDraft draft, final String author, final Instant now) {
        return new Announcement(new AnnouncementState(null, draft.title(), draft.message(), draft.severity(),
                draft.validFrom(), draft.validTo(), draft.targetOperatorIds(), draft.targetRoles(), author, now, now));
    }

    public static Announcement rehydrate(final AnnouncementState state) {
        return new Announcement(state);
    }

    public void revise(final AnnouncementDraft draft, final Instant now) {
        applyContent(draft, now);
    }

    public AnnouncementStatus statusAt(final Instant now) {
        if (validFrom != null && now.isBefore(validFrom)) {
            return AnnouncementStatus.SCHEDULED;
        }
        if (validTo != null && !now.isBefore(validTo)) {
            return AnnouncementStatus.EXPIRED;
        }
        return AnnouncementStatus.ACTIVE;
    }

    public boolean isVisibleTo(final AnnouncementAudience audience, final Instant now) {
        if (statusAt(now) != AnnouncementStatus.ACTIVE) {
            return false;
        }
        if (audience == null) {
            return true;
        }
        final boolean operatorMatches = targetOperatorIds.isEmpty()
                || (audience.operatorId() != null && targetOperatorIds.contains(audience.operatorId()));
        final boolean roleMatches = targetRoles.isEmpty()
                || (audience.role() != null && targetRoles.contains(audience.role()));
        return operatorMatches && roleMatches;
    }

    public boolean isGlobal() {
        return targetOperatorIds.isEmpty() && targetRoles.isEmpty();
    }

    public AnnouncementState state() {
        return new AnnouncementState(announcementId, title, message, severity, validFrom, validTo, targetOperatorIds,
                targetRoles, createdBy, createdAt, updatedAt);
    }

    private void applyContent(final AnnouncementDraft draft, final Instant now) {
        if (draft.validFrom() != null && draft.validTo() != null && !draft.validTo().isAfter(draft.validFrom())) {
            throw new IllegalArgumentException(AnnouncementFailureReason.INVALID_VALIDITY_WINDOW.message());
        }
        final String normalizedTitle = normalizeTitle(draft.title());
        final String normalizedMessage = requireMessage(draft.message());
        final Set<OperatorId> operators = copyOperatorIds(draft.targetOperatorIds());
        final Set<String> roles = copyRoles(draft.targetRoles());
        this.title = normalizedTitle;
        this.message = normalizedMessage;
        this.severity = draft.severity() != null ? draft.severity() : AnnouncementSeverity.INFO;
        this.validFrom = draft.validFrom();
        this.validTo = draft.validTo();
        this.targetOperatorIds = operators;
        this.targetRoles = roles;
        this.updatedAt = Objects.requireNonNull(now, AnnouncementFailureReason.UPDATED_AT_REQUIRED.message());
    }

    private static String normalizeTitle(final String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        final String normalized = value.trim();
        if (normalized.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException(AnnouncementFailureReason.TITLE_TOO_LONG.message());
        }
        return normalized;
    }

    private static String requireMessage(final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(AnnouncementFailureReason.MESSAGE_REQUIRED.message());
        }
        final String normalized = value.trim();
        if (normalized.length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException(AnnouncementFailureReason.MESSAGE_TOO_LONG.message());
        }
        return normalized;
    }

    private static Set<OperatorId> copyOperatorIds(final Set<OperatorId> operatorIds) {
        if (operatorIds == null || operatorIds.isEmpty()) {
            return Set.of();
        }
        if (operatorIds.stream().anyMatch(operatorId -> operatorId == null || operatorId.value() == null
                || operatorId.value() <= 0)) {
            throw new IllegalArgumentException(AnnouncementFailureReason.INVALID_TARGET_OPERATOR.message());
        }
        return Collections.unmodifiableSet(new LinkedHashSet<>(operatorIds));
    }

    private static Set<String> copyRoles(final Set<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return Set.of();
        }
        if (!SUPPORTED_ROLES.containsAll(roles)) {
            throw new IllegalArgumentException(AnnouncementFailureReason.UNSUPPORTED_TARGET_ROLE.message());
        }
        return Collections.unmodifiableSet(new LinkedHashSet<>(roles));
    }
}
