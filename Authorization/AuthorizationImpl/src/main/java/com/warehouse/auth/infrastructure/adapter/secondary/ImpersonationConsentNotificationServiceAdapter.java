package com.warehouse.auth.infrastructure.adapter.secondary;

import com.warehouse.auth.application.port.secondary.ImpersonationConsentNotificationServicePort;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.api.ImpersonationConsentChangedNotificationDto;
import com.warehouse.commonassets.identificator.TenantId;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class ImpersonationConsentNotificationServiceAdapter implements ImpersonationConsentNotificationServicePort {

    private static final String CONSENT_DESTINATION = "/queue/impersonation-consents";

    private final SimpMessagingTemplate messagingTemplate;

    private final UserRepository userRepository;

    public ImpersonationConsentNotificationServiceAdapter(final SimpMessagingTemplate messagingTemplate,
                                                          final UserRepository userRepository) {
        this.messagingTemplate = messagingTemplate;
        this.userRepository = userRepository;
    }

    @Override
    public void notifyConsentsChanged(final TenantId tenantId) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(tenantId);
                }
            });
            return;
        }
        send(tenantId);
    }

    private void send(final TenantId tenantId) {
        final ImpersonationConsentChangedNotificationDto payload =
                new ImpersonationConsentChangedNotificationDto(tenantId.value());
        userRepository.findActiveSuperadminIds(tenantId)
                .forEach(userId -> messagingTemplate.convertAndSendToUser(String.valueOf(userId.value()),
                        CONSENT_DESTINATION, payload));
    }
}
