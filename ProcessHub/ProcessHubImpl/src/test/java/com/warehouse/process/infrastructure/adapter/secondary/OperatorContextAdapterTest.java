package com.warehouse.process.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.repository.OperatorDetails;

class OperatorContextAdapterTest {

    private static final OperatorId OPERATOR_ID = OperatorId.of(10L);

    private final OperatorContext operatorContext = mock(OperatorContext.class);

    private final OperatorContextAdapter adapter = new OperatorContextAdapter(
            () -> Optional.of(new OperatorDetails(OPERATOR_ID, null, null)), operatorContext);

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
