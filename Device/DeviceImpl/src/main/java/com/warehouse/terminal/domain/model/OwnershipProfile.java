package com.warehouse.terminal.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TeamId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.terminal.domain.enumeration.DeviceAssignmentMode;

public class OwnershipProfile {
    private UserId userId;
    private UserId previousUserId;
    private DepartmentCode departmentCode;
    private TeamId teamId;
    private VehicleId vehicleId;
    private String assignedRole;
    private Instant assignedAt;
    private Instant unassignedAt;
    private final TenantId tenantId;
    private DeviceAssignmentMode assignmentMode;

	public OwnershipProfile(final Instant assignedAt, final String assignedRole, final DepartmentCode departmentCode,
			final UserId previousUserId, final TeamId teamId, final Instant unassignedAt, final UserId userId,
			final VehicleId vehicleId, final TenantId tenantId, final DeviceAssignmentMode assignmentMode) {
        this.assignedAt = assignedAt;
        this.assignedRole = assignedRole;
        this.departmentCode = departmentCode;
        this.previousUserId = previousUserId;
        this.teamId = teamId;
        this.unassignedAt = unassignedAt;
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.tenantId = tenantId;
        this.assignmentMode = assignmentMode;
    }

    public static OwnershipProfile initializeOwnership(final String assignedRole,
                                                       final UserId userId,
                                                       final DepartmentCode departmentCode,
                                                       final VehicleId vehicleId,
                                                       final TenantId tenantId) {
        return new OwnershipProfile(Instant.now(), assignedRole, departmentCode, null, null, null, userId, null,
                tenantId, DeviceAssignmentMode.PERSONAL);
    }

    public TenantId tenantId() {
        return tenantId;
    }

    public DeviceAssignmentMode assignmentMode() {
        return assignmentMode;
    }

    public void reassignTo(final UserId newUserId, final Instant timestamp) {
        if (newUserId == null || newUserId.equals(this.userId)) {
            return;
        }
        this.previousUserId = this.userId;
        this.userId = newUserId;
        this.assignedAt = timestamp;
        this.unassignedAt = null;
    }

    public boolean isShared() {
        return DeviceAssignmentMode.SHARED.equals(assignmentMode);
    }

    public Instant assignedAt() {
        return assignedAt;
    }

    public String assignedRole() {
        return assignedRole;
    }

    public DepartmentCode departmentCode() {
        return departmentCode;
    }

    public void assignDepartment(final DepartmentCode departmentCode) {
        this.departmentCode = departmentCode;
    }

    public UserId previousUserId() {
        return previousUserId;
    }

    public TeamId teamId() {
        return teamId;
    }

    public Instant unassignedAt() {
        return unassignedAt;
    }

    public UserId userId() {
        return userId;
    }

    public VehicleId vehicleId() {
        return vehicleId;
    }

    public OwnershipProfile update(final OwnershipProfile ownership) {
        if (ownership.userId() != null) {
            this.userId = ownership.userId();
        }
        if (ownership.previousUserId() != null) {
            this.previousUserId = ownership.previousUserId();
        }
        if (ownership.departmentCode() != null) {
            this.departmentCode = ownership.departmentCode();
        }
        if (ownership.teamId() != null) {
            this.teamId = ownership.teamId();
        }
        if (ownership.vehicleId() != null) {
            this.vehicleId = ownership.vehicleId();
        }
        if (ownership.assignedRole() != null) {
            this.assignedRole = ownership.assignedRole();
        }
        if (ownership.assignedAt() != null) {
            this.assignedAt = ownership.assignedAt();
        }
        if (ownership.unassignedAt() != null) {
            this.unassignedAt = ownership.unassignedAt();
        }
        if (ownership.assignmentMode() != null) {
            this.assignmentMode = ownership.assignmentMode();
        }
        return this;
    }
}
