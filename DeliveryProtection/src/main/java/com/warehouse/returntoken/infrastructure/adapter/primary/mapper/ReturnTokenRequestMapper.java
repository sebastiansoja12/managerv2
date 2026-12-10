package com.warehouse.returntoken.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.returntoken.domain.enumeration.DeliveryStatus;
import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.SupplierId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokenCommand;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.RevokeReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnPackageRequest;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenLookupCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenRequest;
import com.warehouse.security.domain.vo.UserContext;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.DepartmentIdDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnPackageRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenIssuanceRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenLookupRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenRevocationRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenVerifyRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ShipmentIdDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.SupplierIdDto;

public class ReturnTokenRequestMapper {

    public ReturnTokenRequest map(final ReturnTokenRequestDto returnTokenRequest, final OperatorId operatorId,
                                  final UserId userId) {
        final SupplierId supplierId = map(returnTokenRequest.supplierId());
        final List<ReturnPackageRequest> returnPackageRequests = returnTokenRequest.returnPackageRequests()
                .stream()
                .map(this::map)
                .toList();
        return new ReturnTokenRequest(returnPackageRequests, supplierId, operatorId, userId);
    }

    public ReturnPackageRequest map(final ReturnPackageRequestDto returnPackageRequest) {
        return new ReturnPackageRequest(map(returnPackageRequest.shipmentId()),
                map(returnPackageRequest.departmentId()),
                DeliveryStatus.valueOf(returnPackageRequest.deliveryStatus()),
                returnPackageRequest.locked());
    }

    public ReturnTokenCodeCommand map(final ReturnTokenVerifyRequestDto codeRequest, final OperatorId operatorId,
                                      final UserId userId) {
        return new ReturnTokenCodeCommand(map(codeRequest.shipmentId()), new ReturnTokenCode(codeRequest.token()), operatorId, userId);
    }

    public ReturnTokenLookupCommand map(final ReturnTokenLookupRequestDto lookupRequest,
                                        final UserContext userContext) {
        return new ReturnTokenLookupCommand(new ReturnTokenCode(lookupRequest.token()), userContext.departmentId(),
                userContext.operatorId(), userContext.userId(),
                lookupRequest.deviceId() == null ? null : new DeviceId(lookupRequest.deviceId()));
    }

    public IssueReturnTokensCommand map(final ReturnTokenIssuanceRequestDto issuanceRequest,
                                        final OperatorId operatorId, final UserId userId) {
        return new IssueReturnTokensCommand(issuanceRequest.returns()
                .stream()
                .map(issue -> new IssueReturnTokenCommand(map(issue.shipmentId()), map(issue.departmentId())))
                .toList(), operatorId, userId);
    }

    public RevokeReturnTokensCommand map(final ReturnTokenRevocationRequestDto revocationRequest,
                                         final OperatorId operatorId, final UserId userId) {
        return new RevokeReturnTokensCommand(revocationRequest.shipmentIds().stream().map(this::map).toList(),
                operatorId, userId);
    }

    public DepartmentId map(final DepartmentIdDto departmentId) {
        return new DepartmentId(departmentId.value());
    }

    public ShipmentId map(final ShipmentIdDto shipmentId) {
        return new ShipmentId(shipmentId.value());
    }

    public SupplierId map(final SupplierIdDto supplierId) {
        return new SupplierId(supplierId.value());
    }
}
