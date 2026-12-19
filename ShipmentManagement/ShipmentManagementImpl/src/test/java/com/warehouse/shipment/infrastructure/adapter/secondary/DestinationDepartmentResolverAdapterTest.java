package com.warehouse.shipment.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.geocoding.api.AddressNotFoundException;
import com.warehouse.geocoding.api.GeocodingAddressDto;
import com.warehouse.geocoding.api.GeocodingCoordinatesDto;
import com.warehouse.geocoding.api.GeocodingCoordinatesService;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.organisationstructure.deliveryarea.api.DeliveryAreaApiService;
import com.warehouse.organisationstructure.deliveryarea.api.dto.DeliveryLocationDto;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.dto.CoordinatesDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.DestinationDepartmentRequestMapper;
import com.warehouse.voronoi.VoronoiRequestDto;
import com.warehouse.voronoi.VoronoiResponseDto;
import com.warehouse.voronoi.VoronoiService;
import com.warehouse.voronoi.dto.AddressDto;
import com.warehouse.voronoi.dto.DepartmentCodeDto;

@ExtendWith(MockitoExtension.class)
class DestinationDepartmentResolverAdapterTest {

    private static final DepartmentDto ACTIVE_DEPARTMENT = new DepartmentDto(10L, "KT1", "Gliwice", "Zwycięstwa 1",
            "44-100", "PL", new CoordinatesDto(50.29, 18.67), "ACTIVE");

    private static final GeocodingAddressDto GEOCODING_ADDRESS =
            new GeocodingAddressDto("Katowice", "Mariacka 1", "40-001", "PL");

    @Mock
    private GeocodingCoordinatesService geocodingCoordinatesService;

    @Mock
    private DeliveryAreaApiService deliveryAreaApiService;

    @Mock
    private VoronoiService voronoiService;

    @Mock
    private DepartmentApiService departmentApiService;

    @Mock
    private OperatorConfigurationApiService operatorConfigurationApiService;

    private DestinationDepartmentResolverAdapter adapter;

    @BeforeEach
    void setUp() {
        this.adapter = new DestinationDepartmentResolverAdapter(this.geocodingCoordinatesService,
                this.deliveryAreaApiService, this.voronoiService, this.departmentApiService,
                this.operatorConfigurationApiService, new DestinationDepartmentRequestMapper());
        lenient().when(this.geocodingCoordinatesService.findCoordinates(GEOCODING_ADDRESS))
                .thenReturn(new GeocodingCoordinatesDto(50.26, 19.02));
        lenient().when(this.deliveryAreaApiService.findServingDepartment(new DeliveryLocationDto(50.26, 19.02)))
                .thenReturn(Optional.empty());
    }

    @Test
    void shouldResolveNearestOfActiveDepartments() {
        when(this.departmentApiService.getActiveDepartments()).thenReturn(List.of(ACTIVE_DEPARTMENT));
        when(this.voronoiService.findFastestRoute(new VoronoiRequestDto(
                new AddressDto("Katowice", "Mariacka 1", "40-001", CountryCode.PL),
                new com.warehouse.voronoi.dto.CoordinatesDto(50.26, 19.02),
                List.of(new com.warehouse.voronoi.dto.DepartmentDto("KT1", "Gliwice", "Zwycięstwa 1", "44-100", "PL",
                        new com.warehouse.voronoi.dto.CoordinatesDto(50.29, 18.67))))))
                .thenReturn(new VoronoiResponseDto(new DepartmentCodeDto("KT1"), "Gliwice"));
        when(this.departmentApiService.getDepartmentByCode(new DepartmentCode("KT1"))).thenReturn(ACTIVE_DEPARTMENT);

        assertThat(this.adapter.resolve(recipientAddress()).getSuccess()).isEqualTo(new DepartmentId(10L));
    }

    @Test
    void shouldNotResolveDepartmentWhenNoneIsActive() {
        when(this.departmentApiService.getActiveDepartments()).thenReturn(List.of());

        assertThat(this.adapter.resolve(recipientAddress()).getSuccess()).isNull();
        verifyNoInteractions(this.voronoiService);
    }

    @Test
    void shouldReportRecipientAddressThatWasNotFound() {
        when(this.geocodingCoordinatesService.findCoordinates(GEOCODING_ADDRESS))
                .thenThrow(new AddressNotFoundException("no match"));

        assertThat(this.adapter.resolve(recipientAddress()).getFailure())
                .isEqualTo(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND);
        verifyNoInteractions(this.deliveryAreaApiService, this.voronoiService);
    }

    @Test
    void shouldLeaveDepartmentEmptyWhenGeocodingProviderFails() {
        when(this.geocodingCoordinatesService.findCoordinates(GEOCODING_ADDRESS))
                .thenThrow(new IllegalStateException("provider unavailable"));

        final Result<DepartmentId, ErrorCode> department = this.adapter.resolve(recipientAddress());

        assertThat(department.isSuccess()).isTrue();
        assertThat(department.getSuccess()).isNull();
    }

    private Address recipientAddress() {
        return Address.from(Party.builder().city("Katowice").street("Mariacka 1").postalCode("40-001").build()
                .withCountryCode(CountryCode.PL));
    }
}
