package com.warehouse.delivery.infrastructure.adapter.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.delivery.application.port.primary.CourierIntakePortImpl;
import com.warehouse.delivery.application.port.primary.command.SearchCourierIntakesCommand;
import com.warehouse.delivery.application.port.primary.result.CourierIntakePage;
import com.warehouse.delivery.application.port.secondary.CourierIntakeRepository;
import com.warehouse.delivery.domain.vo.CourierIntake;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiResponseMapper;
import com.warehouse.exceptionhandler.ExceptionHandler;

class CourierIntakeControllerTest {

    private final CourierIntakeRepository repository = mock(CourierIntakeRepository.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new CourierIntakeController(
                    new CourierIntakePortImpl(repository), new DeliveryApiRequestMapper(),
                    new DeliveryApiResponseMapper()))
            .setControllerAdvice(new ExceptionHandler())
            .build();

    @Test
    void shouldReturnPageOfWhatCourierBrought() throws Exception {
        final DeliveryStepId stepId = DeliveryStepId.generate();
        when(repository.search(new SearchCourierIntakesCommand(1, 10, COURIER.supplierId(), DESTINATION,
                DeliveryTargetType.PALLET, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 2))))
                .thenReturn(new CourierIntakePage(List.of(
                        new CourierIntake(stepId, PALLET, COURIER, DESTINATION, USER_ID, OCCURRED_AT)), 1, 10, true));

        mockMvc.perform(get("/deliveries/intakes?page=1&size=10&supplierId=11&departmentId=2"
                        + "&targetType=PALLET&broughtFrom=2027-01-01&broughtTo=2027-01-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id.value").value(stepId.value().toString()))
                .andExpect(jsonPath("$.items[0].target.type").value("PALLET"))
                .andExpect(jsonPath("$.items[0].target.id").value("PAL-1"))
                .andExpect(jsonPath("$.items[0].courier.supplierId.value").value(11))
                .andExpect(jsonPath("$.items[0].courier.vehicleId.value").value(21))
                .andExpect(jsonPath("$.items[0].departmentId.value").value(2))
                .andExpect(jsonPath("$.items[0].acceptedBy.value").value(5));
    }

    @ParameterizedTest
    @ValueSource(strings = {"size=101", "page=-1", "targetType=PACKAGE", "broughtFrom=2027-01-02&broughtTo=2027-01-01"})
    void shouldRefuseInvalidSearch(final String query) throws Exception {
        mockMvc.perform(get("/deliveries/intakes?" + query)).andExpect(status().isBadRequest());
    }
}
