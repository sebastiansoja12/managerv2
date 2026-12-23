package com.warehouse.process.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantDetails;

class OperatorContextAdapterTest {

    private static final TenantId OPERATOR_ID = TenantId.of(10L);

    private final TenantContext operatorContext = mock(TenantContext.class);

    private final OperatorContextAdapter adapter = new OperatorContextAdapter(
            () -> Optional.of(new TenantDetails(OPERATOR_ID, null, null)), operatorContext);

    @Test
    void shouldReturnOperatorOfCurrentContext() {
        assertThat(adapter.getCurrentOperatorId()).isEqualTo(OPERATOR_ID);
    }

    @Test
    void shouldRunOperationInContextOfGivenOperator() {
        final Runnable operation = mock(Runnable.class);

        adapter.runAs(OPERATOR_ID, operation);

        verify(operatorContext).runAs(OPERATOR_ID, operation);
    }
}
