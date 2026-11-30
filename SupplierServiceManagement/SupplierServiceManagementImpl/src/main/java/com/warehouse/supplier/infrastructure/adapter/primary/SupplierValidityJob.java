package com.warehouse.supplier.infrastructure.adapter.primary;

import java.time.Duration;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.supplier.application.port.primary.DangerousGoodObserverPort;
import com.warehouse.supplier.application.port.primary.DriverLicenseObserverPort;
import org.springframework.scheduling.annotation.Scheduled;

public class SupplierValidityJob {

    private final DriverLicenseObserverPort driverLicenseObserverPort;

    private final DangerousGoodObserverPort dangerousGoodObserverPort;
    private final ScheduledJobLock scheduledJobLock;

    public SupplierValidityJob(final DriverLicenseObserverPort driverLicenseObserverPort,
                               final DangerousGoodObserverPort dangerousGoodObserverPort,
                               final ScheduledJobLock scheduledJobLock) {
        this.driverLicenseObserverPort = driverLicenseObserverPort;
        this.dangerousGoodObserverPort = dangerousGoodObserverPort;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Scheduled(cron = "${purge.cron.expression}")
    public void invalidateDriverLicenses() {
        this.scheduledJobLock.executeExclusively("supplier-driver-license-validity", Duration.ofMinutes(30),
                Duration.ofMinutes(1), this.driverLicenseObserverPort::run);
    }

    @Scheduled(cron = "${purge.cron.expression}")
    public void invalidateDangerousGoodCertifications() {
        this.scheduledJobLock.executeExclusively("supplier-dangerous-good-validity", Duration.ofMinutes(30),
                Duration.ofMinutes(1), this.dangerousGoodObserverPort::run);
    }
}
