package com.warehouse.commonassets.enumeration;

import static com.warehouse.commonassets.enumeration.ProcessType.ACCEPT;
import static com.warehouse.commonassets.enumeration.ProcessType.COLLECT;
import static com.warehouse.commonassets.enumeration.ProcessType.HANDOVER;
import static com.warehouse.commonassets.enumeration.ProcessType.MISS;
import static com.warehouse.commonassets.enumeration.ProcessType.OUT_FOR_DELIVERY;
import static com.warehouse.commonassets.enumeration.ProcessType.PALLET_SCAN;
import static com.warehouse.commonassets.enumeration.ProcessType.PALLET_UNLOAD;
import static com.warehouse.commonassets.enumeration.ProcessType.REJECT;
import static com.warehouse.commonassets.enumeration.ProcessType.RETURN;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;


public enum TerminalUserRole {

    SUPPLIER(EnumSet.of(COLLECT, OUT_FOR_DELIVERY, HANDOVER, REJECT, RETURN, MISS)),
    WAREHOUSE(EnumSet.of(ACCEPT, PALLET_SCAN, PALLET_UNLOAD, OUT_FOR_DELIVERY)),
    USER(EnumSet.allOf(ProcessType.class)),
    MANAGER(EnumSet.allOf(ProcessType.class)),
    ADMIN(EnumSet.allOf(ProcessType.class)),
    SUPERADMIN(EnumSet.allOf(ProcessType.class)),
    NONE(EnumSet.noneOf(ProcessType.class));

    private final Set<ProcessType> allowedProcesses;

    TerminalUserRole(final Set<ProcessType> allowedProcesses) {
        this.allowedProcesses = allowedProcesses;
    }

    public boolean allows(final ProcessType processType) {
        return allowedProcesses.contains(processType);
    }

    public static TerminalUserRole of(final String role) {
        return Arrays.stream(values())
                .filter(value -> value != NONE && value.name().equals(role))
                .findFirst()
                .orElse(NONE);
    }
}
