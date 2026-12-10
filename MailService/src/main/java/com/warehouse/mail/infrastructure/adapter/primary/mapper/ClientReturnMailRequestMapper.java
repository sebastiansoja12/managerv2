package com.warehouse.mail.infrastructure.adapter.primary.mapper;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.warehouse.mail.domain.model.MailRequest;
import com.warehouse.mail.domain.vo.EmailAddress;
import com.warehouse.returning.api.event.ClientReturnCreatedIntegrationEvent;
import com.warehouse.returning.api.event.ReturnRequestCodeIssuedIntegrationEvent;

public class ClientReturnMailRequestMapper {

    private static final String CODE_TEMPLATE_KEY = "shipment.return.code";
    private static final String CREATED_TEMPLATE_KEY = "shipment.return.created";

    private final MailLocaleResolver mailLocaleResolver;

    public ClientReturnMailRequestMapper(final MailLocaleResolver mailLocaleResolver) {
        this.mailLocaleResolver = mailLocaleResolver;
    }

    public List<MailRequest> map(final ReturnRequestCodeIssuedIntegrationEvent event) {
        return EmailAddress.parse(event.recipientEmail())
                .map(recipient -> new MailRequest(CODE_TEMPLATE_KEY,
                        mailLocaleResolver.forCountry(event.recipientCountryCode()), recipient, Map.of(
                        "trackingNumber", event.trackingNumber(),
                        "code", event.code(),
                        "validMinutes", String.valueOf(event.validMinutes()),
                        "firstName", Objects.toString(event.recipientFirstName(), ""))))
                .map(List::of)
                .orElse(List.of());
    }

    public List<MailRequest> map(final ClientReturnCreatedIntegrationEvent event) {
        return EmailAddress.parse(event.recipientEmail())
                .map(recipient -> new MailRequest(CREATED_TEMPLATE_KEY,
                        mailLocaleResolver.forCountry(event.recipientCountryCode()), recipient, Map.of(
                        "trackingNumber", event.trackingNumber(),
                        "returnTrackingNumber", event.returnTrackingNumber(),
                        "returnToken", event.returnToken(),
                        "firstName", Objects.toString(event.recipientFirstName(), ""))))
                .map(List::of)
                .orElse(List.of());
    }
}
