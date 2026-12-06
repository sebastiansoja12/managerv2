package com.warehouse.returning.infrastructure.adapter.primary.mapper;

import java.time.Instant;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.vo.ReturnResponse;
import com.warehouse.returning.domain.vo.ReturnPage;
import com.warehouse.returning.infrastructure.adapter.primary.api.ReturnPackageIdApi;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.*;

public abstract class ResponseMapper {

	public ResponseMapper() {

	}

	public static ReturnResponseApi toResponseApi(final ReturnResponse res) {
		return new ReturnResponseApi(res.processReturn().stream()
				.map(processReturn -> new ProcessReturnDto(new ShipmentIdDto(processReturn.shipmentId().value()),
						processReturn.returnShipmentId() == null ? null
								: new ShipmentIdDto(processReturn.returnShipmentId().value()),
						new ReturnIdDto(processReturn.returnId().getValue()), processReturn.processStatus().name(),
						processReturn.returnToken() == null ? null
								: new ReturnTokenApi(processReturn.returnToken().value())))
                .toList());
	}

	public static ReturnPackageApi toResponseApi(final ReturnPackage returnPackage) {
		final ReturnPackageIdApi returnPackageId = new ReturnPackageIdApi(returnPackage.getReturnPackageId().value());
		final ShipmentIdApi shipmentId = new ShipmentIdApi(returnPackage.getShipmentId().value());
		final ShipmentIdApi returnShipmentId = returnPackage.getReturnShipmentId() == null ? null
				: new ShipmentIdApi(returnPackage.getReturnShipmentId().value());
		final String reason = returnPackage.getReason();
		final ReturnStatusApi returnStatus = ReturnStatusApi.valueOf(returnPackage.getReturnStatus().name());
		final ReturnTokenApi returnToken = returnPackage.getReturnToken() == null ? null
				: new ReturnTokenApi(returnPackage.getReturnToken().value());
		final DepartmentId assignedDepartmentId = returnPackage.getAssignedDepartmentId();
		final DepartmentId returnedDepartmentId = returnPackage.getReturnedDepartmentId();
		final UserIdApi assignedTo = new UserIdApi(returnPackage.getAssignedTo().value());
		final UserIdApi processedBy = new UserIdApi(returnPackage.getProcessedBy().value());
		final ReasonCodeApi reasonCode = new ReasonCodeApi(returnPackage.getReasonCode().name());
		final Instant createdAt = returnPackage.getCreatedAt();
		final Instant updatedAt = returnPackage.getUpdatedAt();
		return new ReturnPackageApi(returnPackageId, shipmentId, returnShipmentId, reason, returnStatus, returnToken,
				assignedDepartmentId, returnedDepartmentId, assignedTo, processedBy, reasonCode,
                returnPackage.getOperatorId(), createdAt,
				updatedAt);
	}

    public static ReturnPageApi toResponseApi(final ReturnPage returnPage) {
        return new ReturnPageApi(
                returnPage.content().stream().map(ResponseMapper::toResponseApi).toList(),
                returnPage.page(),
                returnPage.size(),
                returnPage.totalElements(),
                returnPage.totalPages());
    }
}
