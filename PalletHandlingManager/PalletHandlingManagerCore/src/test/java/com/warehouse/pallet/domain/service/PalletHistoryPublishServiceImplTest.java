package com.warehouse.pallet.domain.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.pallet.configuration.identificator.PalletId;
import com.warehouse.pallet.configuration.identificator.TenantId;
import com.warehouse.pallet.domain.enumeration.PalletHistoryEventType;
import com.warehouse.pallet.domain.model.Pallet;
import com.warehouse.pallet.domain.model.PalletHistoryEntry;
import com.warehouse.pallet.domain.port.secondary.PalletHistoryRepository;
import com.warehouse.pallet.domain.port.secondary.PalletTrackerServicePort;
import com.warehouse.pallet.domain.vo.TrackingNumber;

@ExtendWith(MockitoExtension.class)
class PalletHistoryPublishServiceImplTest {

    @Mock
    private PalletHistoryRepository palletHistoryRepository;

    @Mock
    private PalletTrackerServicePort palletTrackerServicePort;

    @InjectMocks
    private PalletHistoryPublishServiceImpl palletHistoryPublishService;

    @Test
    void shouldMarkEntryAsPublishedOnlyAfterItIsSent() {
        final PalletHistoryEntry entry = entry();
        when(palletHistoryRepository.findUnpublished(anyInt())).thenReturn(List.of(entry));

        palletHistoryPublishService.publishPending();

        final InOrder order = inOrder(palletTrackerServicePort, palletHistoryRepository);
        order.verify(palletTrackerServicePort).publish(entry);
        order.verify(palletHistoryRepository).markPublished(entry.eventId());
    }

    @Test
    void shouldKeepEntriesPendingWhenSendingFails() {
        final PalletHistoryEntry first = entry();
        final PalletHistoryEntry second = entry();
        when(palletHistoryRepository.findUnpublished(anyInt())).thenReturn(List.of(first, second));
        doThrow(new IllegalStateException("Broker is down")).when(palletTrackerServicePort).publish(first);

        assertThatThrownBy(() -> palletHistoryPublishService.publishPending())
                .isInstanceOf(IllegalStateException.class);

        verify(palletHistoryRepository, never()).markPublished(any());
        verify(palletTrackerServicePort, never()).publish(second);
    }

    private PalletHistoryEntry entry() {
        return PalletHistoryEntry.of(
                Pallet.empty(new PalletId("p1"), new TrackingNumber("PAL1"), new TenantId(1L)),
                PalletHistoryEventType.CREATED, null, null);
    }
}
