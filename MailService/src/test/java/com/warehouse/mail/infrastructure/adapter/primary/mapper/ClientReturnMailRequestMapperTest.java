package com.warehouse.mail.infrastructure.adapter.primary.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.mail.MailFixture;
import com.warehouse.mail.domain.model.MailRequest;
import com.warehouse.returning.api.event.ClientReturnCreatedIntegrationEvent;
import com.warehouse.returning.api.event.ReturnRequestCodeIssuedIntegrationEvent;

class ClientReturnMailRequestMapperTest {

    private final ClientReturnMailRequestMapper mapper =
            new ClientReturnMailRequestMapper(MailFixture.localeResolver());

    @Test
    void shouldMapReturnCreatedMailForRecipientInTheirLanguage() {
        final List<MailRequest> requests = mapper.map(new ClientReturnCreatedIntegrationEvent(new ShipmentId(5L),
                "MGR-RET-1", "MGR-RET-2", "ABC123", "jan@x.pl", "Jan", "DE"));

        assertThat(requests).hasSize(1);
        final MailRequest request = requests.getFirst();
        assertThat(request.templateKey()).isEqualTo("shipment.return.created");
        assertThat(request.locale()).isEqualTo(MailFixture.GERMAN);
        assertThat(request.recipient().value()).isEqualTo("jan@x.pl");
        assertThat(request.variables()).containsEntry("trackingNumber", "MGR-RET-1")
                .containsEntry("returnTrackingNumber", "MGR-RET-2")
                .containsEntry("returnToken", "ABC123")
                .containsEntry("firstName", "Jan");
    }

    @Test
    void shouldSkipMailWhenRecipientEmailIsInvalid() {
        assertThat(mapper.map(new ClientReturnCreatedIntegrationEvent(new ShipmentId(5L),
                "MGR-RET-1", "MGR-RET-2", "ABC123", "not-an-email", null, "PL"))).isEmpty();
    }

    @Test
    void shouldMapCodeMailForRecipientInTheirLanguage() {
        final List<MailRequest> requests = mapper.map(new ReturnRequestCodeIssuedIntegrationEvent(new ShipmentId(5L),
                "MGR-RET-1", "012345", 15, "jan@x.pl", "Jan", "PL"));

        assertThat(requests).hasSize(1);
        final MailRequest request = requests.getFirst();
        assertThat(request.templateKey()).isEqualTo("shipment.return.code");
        assertThat(request.locale()).isEqualTo(MailFixture.POLISH);
        assertThat(request.recipient().value()).isEqualTo("jan@x.pl");
        assertThat(request.variables()).containsEntry("trackingNumber", "MGR-RET-1")
                .containsEntry("code", "012345")
                .containsEntry("validMinutes", "15")
                .containsEntry("firstName", "Jan");
    }
}
