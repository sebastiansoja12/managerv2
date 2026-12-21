package com.warehouse.organisationstructure.operator.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorRepository;

@ExtendWith(MockitoExtension.class)
class OperatorIdAllocatorTest {

    @Mock
    private OperatorRepository operatorRepository;

    @Test
    void shouldStartFromMinimumWhenNoOperatorExists() {
        when(operatorRepository.findMaxOperatorIdValue()).thenReturn(Optional.empty());

        assertEquals(OperatorId.of(10000L), new OperatorIdAllocator(operatorRepository).next());
    }

    @Test
    void shouldTakeNextValueAfterMaximum() {
        when(operatorRepository.findMaxOperatorIdValue()).thenReturn(Optional.of(10004L));

        assertEquals(OperatorId.of(10005L), new OperatorIdAllocator(operatorRepository).next());
    }

    @Test
    void shouldFailWhenFiveDigitRangeIsExhausted() {
        when(operatorRepository.findMaxOperatorIdValue()).thenReturn(Optional.of(99999L));

        final IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> new OperatorIdAllocator(operatorRepository).next());

        assertEquals("No available 5 digit operator id", exception.getMessage());
    }
}
