package com.warehouse.returning.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.OperatorDto;
import com.warehouse.organisationstructure.api.dto.OperatorIdDto;
import com.warehouse.returning.domain.vo.ReturnRequestOperator;

class OperatorReturnsServiceAdapterTest {

    private final OperatorApiService operatorApiService = mock(OperatorApiService.class);
    private final OperatorConfigurationApiService configurationApiService = mock(OperatorConfigurationApiService.class);
    private final OperatorReturnsServiceAdapter adapter = new OperatorReturnsServiceAdapter(operatorApiService,
            configurationApiService, new OperatorContext());

    @Test
    void shouldAcceptReturnsWhenOperatorIsActiveAndHasFeature() {
        when(operatorApiService.isActive(new OperatorId(7L))).thenReturn(true);
        when(configurationApiService.getCurrentFeatures()).thenAnswer(invocation ->
                ((UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication())
                        .getOperatorId().equals(new OperatorId(7L)) ? Set.of(Feature.RETURN_SHIPMENTS) : Set.of());

        assertThat(adapter.acceptsReturns(new OperatorId(7L))).isTrue();
    }

    @Test
    void shouldNotAcceptReturnsForInactiveOperator() {
        when(operatorApiService.isActive(new OperatorId(7L))).thenReturn(false);

        assertThat(adapter.acceptsReturns(new OperatorId(7L))).isFalse();
        verifyNoInteractions(configurationApiService);
    }

    @Test
    void shouldListOnlyOperatorsWithReturns() {
        when(operatorApiService.findActiveOperators()).thenReturn(Set.of(new OperatorIdDto(7L), new OperatorIdDto(8L)));
        when(operatorApiService.isActive(new OperatorId(7L))).thenReturn(true);
        when(operatorApiService.isActive(new OperatorId(8L))).thenReturn(true);
        when(configurationApiService.getCurrentFeatures()).thenAnswer(invocation ->
                ((UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication())
                        .getOperatorId().equals(new OperatorId(7L)) ? Set.of(Feature.RETURN_SHIPMENTS) : Set.of());
        when(operatorApiService.getById(new OperatorId(7L))).thenReturn(new OperatorDto(new OperatorId(7L), null,
                null, false, false, false, null, null, "Fast Parcel", null, null, null, null, null, null, null));

        assertThat(adapter.findOperatorsAcceptingReturns())
                .containsExactly(new ReturnRequestOperator(new OperatorId(7L), "Fast Parcel"));
    }
}
