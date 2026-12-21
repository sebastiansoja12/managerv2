package com.warehouse.mail.infrastructure.adapter.primary.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.mail.MailFixture;
import com.warehouse.mail.domain.model.MailRequest;
import com.warehouse.mail.infrastructure.adapter.primary.kafka.event.HandoverTokenIssuedIntegrationEvent;

class HandoverTokenMailRequestMapperTest {

    private final HandoverTokenMailRequestMapper mapper =
            new HandoverTokenMailRequestMapper(MailFixture.localeResolver());

    @Test
    void shouldMapCodeMailForRecipientInTheirLanguage() {
        final List<MailRequest> requests = mapper.map(event("jan@x.pl", "Jan", "DE"));

        assertThat(requests).hasSize(1);
        final MailRequest request = requests.getFirst();
        assertThat(request.templateKey()).isEqualTo("shipment.handover.code");
        assertThat(request.locale()).isEqualTo(MailFixture.GERMAN);
        assertThat(request.recipient().value()).isEqualTo("jan@x.pl");
        assertThat(request.variables()).containsEntry("trackingNumber", "MGR-1")
                .containsEntry("code", "482913")
                .containsEntry("firstName", "Jan");
    }

    @Test
    void shouldFormatValidityInWarsawTime() {
        final List<MailRequest> requests = mapper.map(event("jan@x.pl", "Jan", "PL"));

        assertThat(requests.getFirst().variables()).containsEntry("validUntil", "14.12.2026 11:00");
    }

    @Test
    void shouldFormatValidityInWarsawSummerTime() {
        final HandoverTokenIssuedIntegrationEvent summerEvent = new HandoverTokenIssuedIntegrationEvent(
                UUID.randomUUID(), new ShipmentId(5L), new TrackingNumber("MGR-1"), new OperatorId(7L), "482913",
                "jan@x.pl", "Jan", "PL", Instant.parse("2026-07-14T10:00:00Z"), Instant.parse("2026-07-13T10:00:00Z"));

        assertThat(mapper.map(summerEvent).getFirst().variables()).containsEntry("validUntil", "14.07.2026 12:00");
    }

    @Test
    void shouldUseEmptyFirstNameWhenMissing() {
        assertThat(mapper.map(event("jan@x.pl", null, "PL")).getFirst().variables())
                .containsEntry("firstName", "");
    }

    @Test
    void shouldSkipMailWhenRecipientEmailIsInvalid() {
        assertThat(mapper.map(event("not-an-email", "Jan", "PL"))).isEmpty();
    }

    @Test
    void shouldNotExposeCodeOrRecipientInToString() {
        assertThat(event("jan@x.pl", "Jan", "PL").toString()).doesNotContain("482913").doesNotContain("jan@x.pl")
                .doesNotContain("Jan");
    }

    private HandoverTokenIssuedIntegrationEvent event(final String email, final String firstName,
                                                      final String countryCode) {
        return new HandoverTokenIssuedIntegrationEvent(UUID.randomUUID(), new ShipmentId(5L),
                new TrackingNumber("MGR-1"), new OperatorId(7L), "482913", email, firstName, countryCode,
                Instant.parse("2026-12-14T10:00:00Z"), Instant.parse("2026-12-13T10:00:00Z"));
    }
}
