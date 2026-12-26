package com.warehouse.pallet.domain.service;

import org.springframework.stereotype.Service;

import com.warehouse.pallet.domain.port.secondary.PalletHistoryRepository;
import com.warehouse.pallet.domain.port.secondary.PalletTrackerServicePort;

@Service
public class PalletHistoryPublishServiceImpl implements PalletHistoryPublishService {

    private static final int BATCH_SIZE = 100;

    private final PalletHistoryRepository palletHistoryRepository;

    private final PalletTrackerServicePort palletTrackerServicePort;

    public PalletHistoryPublishServiceImpl(final PalletHistoryRepository palletHistoryRepository,
                                           final PalletTrackerServicePort palletTrackerServicePort) {
        this.palletHistoryRepository = palletHistoryRepository;
        this.palletTrackerServicePort = palletTrackerServicePort;
    }

    @Override
    public void publishPending() {
        this.palletHistoryRepository.findUnpublished(BATCH_SIZE).forEach(entry -> {
            this.palletTrackerServicePort.publish(entry);
            this.palletHistoryRepository.markPublished(entry.eventId());
        });
    }
}
