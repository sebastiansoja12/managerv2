package com.warehouse.returning.infrastructure.adapter.secondary;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import com.warehouse.returning.configuration.ShipmentProperties;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;
import com.warehouse.returning.domain.enumeration.ErrorCode;
import com.warehouse.returning.domain.enumeration.ResponseStatus;
import com.warehouse.returning.domain.helper.Result;
import com.warehouse.returning.domain.port.secondary.ShipmentNotifyClientPort;
import com.warehouse.returning.domain.vo.ReturnPackageSnapshot;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ShipmentReturnRequestApi;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ErrorCodeMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.RequestMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentNotifyClientAdapter implements ShipmentNotifyClientPort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentNotifyClientAdapter.class);

    private final RestClient restClient;

    private final CurrentUserService currentUserService;

    public ShipmentNotifyClientAdapter(final ShipmentProperties properties,
                                       final CurrentUserService currentUserService) {
        this.restClient = RestClient.builder().baseUrl(properties.getUrl()).build();
        this.currentUserService = currentUserService;
    }

    @Override
    public Result<ResponseStatus, ErrorCode> notifyReturnChanged(final ReturnPackageSnapshot snapshot) {
        final ShipmentReturnRequestApi request = RequestMapper.toShipmentReturnRequestApi(snapshot);
        final ResponseEntity<Void> responseEntity = restClient.put()
                .uri("/v1/api/shipments/returns")
                .body(request)
                .contentType(MediaType.APPLICATION_JSON)
                .headers(httpHeaders -> currentUserService.accessToken().ifPresent(httpHeaders::setBearerAuth))
                .retrieve()
                .toBodilessEntity();

        if (responseEntity.getStatusCode().is2xxSuccessful()) {
            return Result.success(ResponseStatus.OK);
        } else {
            return Result.failure(ErrorCodeMapper.map(responseEntity.getStatusCode()));
        }
    }
}
