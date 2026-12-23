package com.warehouse.supplier.application.port.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.supplier.application.port.secondary.TenantServicePort;
import com.warehouse.supplier.application.port.secondary.SupplierRepository;
import com.warehouse.supplier.domain.model.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;

public class DangerousGoodObserverPortImpl implements DangerousGoodObserverPort {

    private static final Logger log = LoggerFactory.getLogger(DangerousGoodObserverPortImpl.class);

    private final TenantServicePort tenantServicePort;

    private final SupplierRepository supplierRepository;

    private final TenantContext tenantContext;

    public DangerousGoodObserverPortImpl(final TenantServicePort tenantServicePort,
                                         final SupplierRepository supplierRepository,
                                         final TenantContext tenantContext) {
        this.tenantServicePort = tenantServicePort;
        this.supplierRepository = supplierRepository;
        this.tenantContext = tenantContext;
    }

    @Override
    public void run() {
        log.info("===============  Checking dangerous good certifications validity ===============");
        this.tenantServicePort.findActiveTenants().forEach(this::run);
        log.info("===============  Checking dangerous good certifications validity finished ===============");
    }

    @Override
    public int run(final TenantId tenantId) {
        final Instant now = Instant.now();
        return this.tenantContext.runAs(tenantId, () -> {
            final List<Supplier> suppliers = this.supplierRepository.findAllWithExpiredDangerousGoodCertification(now);
            suppliers.forEach(supplier -> {
                log.warn("Suppliers {} dangerous good certification expired!", supplier.supplierCode().value());
                supplier.markCertificationAsInvalid();
                this.supplierRepository.update(supplier);
            });
            return suppliers.size();
        });
    }
}
