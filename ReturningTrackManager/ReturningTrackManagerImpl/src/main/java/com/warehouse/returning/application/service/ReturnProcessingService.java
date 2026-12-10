package com.warehouse.returning.application.service;

import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.event.ReturnPackageChanged;
import com.warehouse.returning.domain.event.ReturnPackageCreated;
import com.warehouse.returning.domain.event.ReturnPackageCompleted;
import com.warehouse.returning.domain.event.ReturnPackageProcessingStarted;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.port.secondary.ReturnRepository;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.domain.vo.UserId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReturnProcessingService {

    private final ReturnRepository returnRepository;
    private final ApplicationEventPublisher domainEventPublisher;
    private final ReturnTokenServicePort returnTokenServicePort;

    public ReturnProcessingService(final ReturnRepository returnRepository,
                                   final ApplicationEventPublisher domainEventPublisher,
                                   final ReturnTokenServicePort returnTokenServicePort) {
        this.returnRepository = returnRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.returnTokenServicePort = returnTokenServicePort;
    }

    @Transactional
    public void register(final ReturnPackage returnPackage) {
        returnRepository.createOrUpdate(returnPackage);
        domainEventPublisher.publishEvent(new ReturnPackageCreated(returnPackage.toSnapshot(), returnPackage.getUpdatedAt()));
    }

    @Transactional
    public void registerAll(final List<ReturnPackage> returnPackages) {
        returnPackages.forEach(this::register);
    }

    @Transactional
    public void changeReasonCode(final ReturnPackageId returnPackageId, final ReasonCode reasonCode,
                                 final OperatorId operatorId) {
        final ReturnPackage returnPackage = returnRepository.findById(returnPackageId, operatorId);
        returnPackage.changeReasonCode(reasonCode);
        returnRepository.createOrUpdate(returnPackage);
        domainEventPublisher.publishEvent(new ReturnPackageChanged(returnPackage.toSnapshot(), returnPackage.getUpdatedAt()));
    }

    @Transactional
    public void assign(final ReturnPackageId returnPackageId, final UserId assignee, final OperatorId operatorId) {
        final ReturnPackage returnPackage = returnRepository.findById(returnPackageId, operatorId);
        returnPackage.assignTo(assignee);
        returnRepository.createOrUpdate(returnPackage);
        domainEventPublisher.publishEvent(new ReturnPackageChanged(returnPackage.toSnapshot(), returnPackage.getUpdatedAt()));
    }

    @Transactional
    public void startProcessing(final ReturnPackageId returnPackageId, final OperatorId operatorId) {
        final ReturnPackage returnPackage = returnRepository.findForProcessing(returnPackageId, operatorId);
        final ReturnPackageProcessingStarted event = returnPackage.markAsProcessing();
        returnRepository.createOrUpdate(returnPackage);
        domainEventPublisher.publishEvent(event);
    }

    @Transactional
    public void complete(final ReturnPackageId returnPackageId, final OperatorId operatorId) {
        final ReturnPackage returnPackage = returnRepository.findForProcessing(returnPackageId, operatorId);
        returnPackage.markAsCompleted();
        returnRepository.createOrUpdate(returnPackage);
        domainEventPublisher.publishEvent(new ReturnPackageCompleted(returnPackage.toSnapshot(), returnPackage.getUpdatedAt()));
    }

    @Transactional
    public void cancel(final ReturnPackageId returnPackageId, final OperatorId operatorId) {
        final ReturnPackage returnPackage = returnRepository.findForProcessing(returnPackageId, operatorId);
        returnPackage.markAsCanceled().ifPresent(event -> {
            returnRepository.createOrUpdate(returnPackage);
            domainEventPublisher.publishEvent(event);
        });
    }

    @Transactional
    public void authorize(final ShipmentId returnShipmentId, final OperatorId operatorId) {
        returnRepository.findLatestByReturnShipmentIdAndOperatorId(returnShipmentId, operatorId)
                .ifPresent(returnPackage -> returnPackage.authorize().ifPresent(event -> {
                    returnRepository.createOrUpdate(returnPackage);
                    domainEventPublisher.publishEvent(event);
                }));
    }
}
