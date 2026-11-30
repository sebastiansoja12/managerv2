package com.warehouse.supplier.application.port.primary;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.supplier.application.port.secondary.OperatorServicePort;
import com.warehouse.supplier.application.port.secondary.SupplierRepository;
import com.warehouse.supplier.domain.model.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;

public class DangerousGoodObserverPortImpl implements DangerousGoodObserverPort {

    private static final Logger log = LoggerFactory.getLogger(DangerousGoodObserverPortImpl.class);

    private final OperatorServicePort operatorServicePort;

    private final SupplierRepository supplierRepository;

    private final OperatorContext operatorContext;

    public DangerousGoodObserverPortImpl(final OperatorServicePort operatorServicePort,
                                         final SupplierRepository supplierRepository,
                                         final OperatorContext operatorContext) {
        this.operatorServicePort = operatorServicePort;
        this.supplierRepository = supplierRepository;
        this.operatorContext = operatorContext;
    }

    @Override
    public void run() {
        log.info("===============  Checking dangerous good certifications validity ===============");
        this.operatorServicePort.findActiveOperators().forEach(this::run);
        log.info("===============  Checking dangerous good certifications validity finished ===============");
    }

    @Override
    public int run(final OperatorId operatorId) {
        final Instant now = Instant.now();
        return this.operatorContext.runAs(operatorId, () -> {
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
