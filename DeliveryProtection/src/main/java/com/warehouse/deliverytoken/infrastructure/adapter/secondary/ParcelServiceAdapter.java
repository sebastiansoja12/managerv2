package com.warehouse.deliverytoken.infrastructure.adapter.secondary;

import java.util.Objects;

import com.warehouse.deliverytoken.infrastructure.adapter.secondary.exception.TechnicalException;
import com.warehouse.deliverytoken.configuration.ShipmentProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.support.RestGatewaySupport;

import com.warehouse.deliverytoken.domain.vo.Parcel;
import com.warehouse.deliverytoken.domain.vo.ParcelId;
import com.warehouse.deliverytoken.domain.port.secondary.ParcelServicePort;
import com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto.ParcelDto;
import com.warehouse.deliverytoken.infrastructure.adapter.secondary.exception.CommunicationException;
import com.warehouse.deliverytoken.infrastructure.adapter.secondary.mapper.ParcelResponseMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ParcelServiceAdapter extends RestGatewaySupport implements ParcelServicePort {

    private static final Logger log = LoggerFactory.getLogger(ParcelServiceAdapter.class);

    private final ShipmentProperties shipmentProperties;

    private final ParcelResponseMapper responseMapper = new ParcelResponseMapper();

    public ParcelServiceAdapter(final ShipmentProperties shipmentProperties) {
        this.shipmentProperties = shipmentProperties;
    }

    @Override
    public Parcel downloadParcel(final ParcelId parcelId) {
        final String serviceName = shipmentProperties.name();
        try {
            final ResponseEntity<ParcelDto> responseEntity = getRestTemplate().getForEntity(
                    String.format(shipmentProperties.url(), serviceName) + parcelId.value(), ParcelDto.class);
            return responseMapper.map(Objects.requireNonNull(responseEntity.getBody()));
        } catch (final HttpClientErrorException exception) {
            log.info("Connection with {} could not be established", serviceName);
            throw new CommunicationException(serviceName);
        } catch (final HttpServerErrorException exception) {
            log.info("Technical exception while connecting with {}", serviceName);
            throw new TechnicalException(serviceName);
        }
    }
}
