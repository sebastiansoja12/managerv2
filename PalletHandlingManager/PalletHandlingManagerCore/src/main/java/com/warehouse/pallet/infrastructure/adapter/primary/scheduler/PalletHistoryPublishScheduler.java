package com.warehouse.pallet.infrastructure.adapter.primary.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.warehouse.pallet.domain.service.PalletHistoryPublishService;

@Component
public class PalletHistoryPublishScheduler {

    private final PalletHistoryPublishService palletHistoryPublishService;

    public PalletHistoryPublishScheduler(final PalletHistoryPublishService palletHistoryPublishService) {
        this.palletHistoryPublishService = palletHistoryPublishService;
    }

    @Scheduled(fixedDelayString = "${manager.pallet.history.publish-delay-ms:1000}")
    public void publishPending() {
        this.palletHistoryPublishService.publishPending();
    }
}
