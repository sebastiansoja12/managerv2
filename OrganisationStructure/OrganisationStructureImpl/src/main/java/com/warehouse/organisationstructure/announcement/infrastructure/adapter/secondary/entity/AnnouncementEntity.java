package com.warehouse.organisationstructure.announcement.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementState;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity(name = "organisationstructure.AnnouncementEntity")
@Table(name = "announcements")
public class AnnouncementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private AnnouncementSeverity severity;

    @Column(name = "valid_from")
    private Instant validFrom;

    @Column(name = "valid_to")
    private Instant validTo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "announcement_target_operators", joinColumns = @JoinColumn(name = "announcement_id"))
    @Column(name = "operator_id", nullable = false)
    private Set<Long> targetOperatorIds = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "announcement_target_roles", joinColumns = @JoinColumn(name = "announcement_id"))
    @Column(name = "role", nullable = false, length = 30)
    private Set<String> targetRoles = new LinkedHashSet<>();

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AnnouncementEntity() {
    }

    public AnnouncementEntity(final AnnouncementState state) {
        this.id = state.announcementId() != null ? state.announcementId().getValue() : null;
        this.title = state.title();
        this.message = state.message();
        this.severity = state.severity();
        this.validFrom = state.validFrom();
        this.validTo = state.validTo();
        this.targetOperatorIds = state.targetOperatorIds().stream()
                .map(OperatorId::value)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        this.targetRoles = new LinkedHashSet<>(state.targetRoles());
        this.createdBy = state.createdBy();
        this.createdAt = state.createdAt();
        this.updatedAt = state.updatedAt();
    }

    public AnnouncementState state() {
        return new AnnouncementState(AnnouncementId.of(id), title, message, severity, validFrom, validTo,
                targetOperatorIds.stream().map(OperatorId::of).collect(Collectors.toCollection(LinkedHashSet::new)),
                new LinkedHashSet<>(targetRoles), createdBy, createdAt, updatedAt);
    }
}
