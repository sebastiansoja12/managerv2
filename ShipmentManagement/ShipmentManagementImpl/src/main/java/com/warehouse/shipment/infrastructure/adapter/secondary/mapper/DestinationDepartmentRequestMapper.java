package com.warehouse.shipment.infrastructure.adapter.secondary.mapper;

import com.warehouse.geocoding.api.GeocodingAddressDto;
import com.warehouse.geocoding.api.GeocodingCoordinatesDto;
import com.warehouse.organisationstructure.deliveryarea.api.dto.DeliveryLocationDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.voronoi.VoronoiRequestDto;
import com.warehouse.voronoi.dto.AddressDto;
import com.warehouse.voronoi.dto.CoordinatesDto;

import java.util.List;

public class DestinationDepartmentRequestMapper {

    public GeocodingAddressDto toGeocodingAddress(final Address address) {
        return new GeocodingAddressDto(address.getCity(), address.getStreet(), address.getPostalCode(),
                address.getCountryCode().name());
    }

    public DeliveryLocationDto toDeliveryLocation(final GeocodingCoordinatesDto coordinates) {
        return new DeliveryLocationDto(coordinates.latitude(), coordinates.longitude());
    }

    public VoronoiRequestDto toVoronoiRequest(final Address address, final GeocodingCoordinatesDto coordinates,
                                              final List<DepartmentDto> departments) {
        return new VoronoiRequestDto(
                new AddressDto(address.getCity(), address.getStreet(), address.getPostalCode(),
                        address.getCountryCode()),
                new CoordinatesDto(coordinates.latitude(), coordinates.longitude()),
                departments.stream().map(this::toVoronoiDepartment).toList());
    }

    private com.warehouse.voronoi.dto.DepartmentDto toVoronoiDepartment(final DepartmentDto department) {
        return new com.warehouse.voronoi.dto.DepartmentDto(department.departmentCode(), department.city(),
                department.street(), department.zipCode(), department.countryCode(),
                new CoordinatesDto(department.coordinates().latitude(), department.coordinates().longitude()));
    }
}
