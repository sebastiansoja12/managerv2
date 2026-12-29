package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.geocoding.api.AddressNotFoundException;
import com.warehouse.geocoding.api.GeocodingCoordinatesDto;
import com.warehouse.geocoding.api.GeocodingCoordinatesService;
import com.warehouse.shipment.application.port.secondary.DestinationDepartmentResolverPort;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.UncoveredPostalCodePolicyDto;
import com.warehouse.organisationstructure.deliveryarea.api.DeliveryAreaApiService;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.DestinationDepartmentRequestMapper;
import com.warehouse.voronoi.VoronoiResponseDto;
import com.warehouse.voronoi.VoronoiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class DestinationDepartmentResolverAdapter implements DestinationDepartmentResolverPort {

    private static final Logger log = LoggerFactory.getLogger(DestinationDepartmentResolverAdapter.class);

    private final GeocodingCoordinatesService geocodingCoordinatesService;

    private final DeliveryAreaApiService deliveryAreaApiService;

    private final VoronoiService voronoiService;

    private final DepartmentApiService departmentApiService;

    private final TenantConfigurationApiService tenantConfigurationApiService;

    private final DestinationDepartmentRequestMapper destinationDepartmentRequestMapper;

    public DestinationDepartmentResolverAdapter(final GeocodingCoordinatesService geocodingCoordinatesService,
                                                final DeliveryAreaApiService deliveryAreaApiService,
                                                final VoronoiService voronoiService,
                                                final DepartmentApiService departmentApiService,
                                                final TenantConfigurationApiService tenantConfigurationApiService,
                                                final DestinationDepartmentRequestMapper destinationDepartmentRequestMapper) {
        this.geocodingCoordinatesService = geocodingCoordinatesService;
        this.deliveryAreaApiService = deliveryAreaApiService;
        this.voronoiService = voronoiService;
        this.departmentApiService = departmentApiService;
        this.tenantConfigurationApiService = tenantConfigurationApiService;
        this.destinationDepartmentRequestMapper = destinationDepartmentRequestMapper;
    }

    @Override
    public Result<DepartmentId, ErrorCode> resolve(final Address recipientAddress) {
        try {
            final GeocodingCoordinatesDto coordinates = this.geocodingCoordinatesService.findCoordinates(
                    this.destinationDepartmentRequestMapper.toGeocodingAddress(recipientAddress));
            if (coordinates == null || coordinates.latitude() == null || coordinates.longitude() == null) {
                return Result.success(null);
            }
            return Result.success(this.deliveryAreaApiService.findServingDepartment(
                            this.destinationDepartmentRequestMapper.toDeliveryLocation(coordinates))
                    .or(() -> uncoveredAddressDepartment(recipientAddress, coordinates))
                    .orElse(null));
        } catch (final AddressNotFoundException exception) {
            log.warn("Recipient address {}, {} was not found", recipientAddress.getPostalCode(),
                    recipientAddress.getCity());
            return Result.failure(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND);
        } catch (final RuntimeException exception) {
            log.error("Destination department lookup failed for {}, {}: {}", recipientAddress.getPostalCode(),
                    recipientAddress.getCity(), exception.getMessage());
            return Result.failure(ErrorCode.SERVICE_UNAVAILABLE);
        }
    }

    private Optional<DepartmentId> uncoveredAddressDepartment(final Address recipientAddress,
                                                              final GeocodingCoordinatesDto coordinates) {
        final Optional<DepartmentId> nearestDepartment = nearestDepartment(recipientAddress, coordinates);
        final UncoveredPostalCodePolicyDto policy = uncoveredPostalCodePolicy(nearestDepartment.orElse(null));
        if (policy == UncoveredPostalCodePolicyDto.BLOCK) {
            log.warn("Address {}, {} is not covered by any delivery area and automatic assignment is blocked",
                    recipientAddress.getPostalCode(), recipientAddress.getCity());
            return Optional.empty();
        }
        if (policy == UncoveredPostalCodePolicyDto.WARN) {
            log.warn("Address {}, {} is not covered by any delivery area, the nearest department is assigned",
                    recipientAddress.getPostalCode(), recipientAddress.getCity());
        }
        return nearestDepartment;
    }

    private UncoveredPostalCodePolicyDto uncoveredPostalCodePolicy(final DepartmentId nearestDepartmentId) {
        final DepartmentConfigurationDto configuration = nearestDepartmentId == null
                ? this.tenantConfigurationApiService.getCurrentDepartmentConfiguration()
                : this.tenantConfigurationApiService.getDepartmentConfiguration(nearestDepartmentId);
        if (configuration == null || configuration.deliveryAreaPolicy() == null
                || configuration.deliveryAreaPolicy().uncoveredPostalCodePolicy() == null) {
            return UncoveredPostalCodePolicyDto.WARN;
        }
        return configuration.deliveryAreaPolicy().uncoveredPostalCodePolicy();
    }

    private Optional<DepartmentId> nearestDepartment(final Address recipientAddress,
                                                     final GeocodingCoordinatesDto coordinates) {
        final List<DepartmentDto> departments = this.departmentApiService.getActiveDepartments();
        if (departments.isEmpty()) {
            return Optional.empty();
        }
        final VoronoiResponseDto response = this.voronoiService.findFastestRoute(
                this.destinationDepartmentRequestMapper.toVoronoiRequest(recipientAddress, coordinates, departments));
        if (response == null || response.departmentCode() == null || response.departmentCode().value() == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.departmentApiService.getDepartmentByCode(
                        new DepartmentCode(response.departmentCode().value())))
                .map(department -> new DepartmentId(department.departmentId()));
    }
}
