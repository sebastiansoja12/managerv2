package com.warehouse.deliverytoken.infrastructure.adapter.secondary;

import static org.mapstruct.factory.Mappers.getMapper;

import java.util.Objects;

import com.warehouse.deliverytoken.infrastructure.adapter.secondary.exception.TechnicalException;
import com.warehouse.tools.shipment.ShipmentProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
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

    private final ParcelResponseMapper responseMapper = getMapper(ParcelResponseMapper.class);
    
    private final String url = "/v1/api/%s/%s";

    public ParcelServiceAdapter(final ShipmentProperties shipmentProperties) {
        this.shipmentProperties = shipmentProperties;
    }

    @Override
    public Parcel downloadParcel(ParcelId parcelId) {
        final ShipmentConfiguration shipmentConfiguration = new ShipmentConfiguration(shipmentProperties);
        try {
            return downloadParcel(parcelId, shipmentConfiguration);
        } catch (HttpClientErrorException exception) {
            log.info("Connection with {} could not be established", shipmentConfiguration.getName());
            throw new CommunicationException(shipmentConfiguration.getName());
        } catch (HttpServerErrorException exception) {
            log.info("Technical exception while connecting with {}", shipmentConfiguration.getName());
            throw new TechnicalException(shipmentConfiguration.getName());
        }
    }

	private Parcel downloadParcel(ParcelId parcelId, ShipmentConfiguration conf)
            throws ResourceAccessException {

		final ResponseEntity<ParcelDto> responseEntity = getRestTemplate().getForEntity(
                String.format(conf.getUrl(), conf.getName()) + parcelId.value(), ParcelDto.class);

		return responseMapper.map(Objects.requireNonNull(responseEntity.getBody()));
	}

    private static final class ShipmentConfiguration {

        private final ShipmentProperties shipmentProperties;

        public ShipmentConfiguration(final ShipmentProperties shipmentProperties) {
            this.shipmentProperties = shipmentProperties;
        }

        public String getUrl() {
            return shipmentProperties.getUrl();
        }

        public String getName() {
            return shipmentProperties.getName();
        }

        public ShipmentProperties getShipmentProperties() {
            return shipmentProperties;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof ShipmentConfiguration other)) {
                return false;
            }
            return Objects.equals(shipmentProperties, other.shipmentProperties);
        }

        @Override
        public int hashCode() {
            return Objects.hash(shipmentProperties);
        }

        @Override
        public String toString() {
            return "ParcelServiceAdapter.ShipmentConfiguration(shipmentProperties=" + shipmentProperties + ")";
        }
    }
}
