package com.warehouse.mail.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.mail.MailFixture;
import com.warehouse.mail.domain.model.MailMessage;
import com.warehouse.mail.domain.model.MailRequest;
import com.warehouse.mail.domain.model.MailTemplate;
import com.warehouse.mail.domain.service.MailTemplateRenderer;
import com.warehouse.mail.infrastructure.adapter.primary.kafka.event.HandoverTokenIssuedIntegrationEvent;
import com.warehouse.mail.infrastructure.adapter.primary.mapper.HandoverTokenMailRequestMapper;

class HandoverCodeMailTemplateTest {

    private static final Path CHANGELOG = Path.of("../Application/src/main/resources/changelog/db/postgresql/changes/"
            + "2026-12-13-handover-code-mail-templates.xml");

    @Test
    void shouldRenderCodeMailInEveryLanguage() throws Exception {
        final MailRequest request = new HandoverTokenMailRequestMapper(MailFixture.localeResolver())
                .map(new HandoverTokenIssuedIntegrationEvent(UUID.randomUUID(), new ShipmentId(5L),
                        new TrackingNumber("MGR-1"), new OperatorId(7L), "482913", "jan@x.pl", "Jan", "PL",
                        Instant.parse("2026-12-14T10:00:00Z"), Instant.parse("2026-12-13T10:00:00Z")))
                .getFirst();
        final Map<String, String> variables = new HashMap<>(request.variables());
        variables.put("fromName", "Manager");
        final List<MailTemplate> templates = seededTemplates();

        assertThat(templates).extracting(template -> template.locale().toLanguageTag())
                .containsExactlyInAnyOrder("pl", "en", "de");
        templates.forEach(template -> {
            final MailMessage message = new MailTemplateRenderer().render(template,
                    new MailRequest(template.key(), template.locale(), request.recipient(), variables));

            assertThat(template.key()).isEqualTo(request.templateKey());
            assertThat(message.subject()).contains("MGR-1");
            assertThat(message.body()).contains("MGR-1", "482913", "14.12.2026 11:00", "Jan", "Manager")
                    .doesNotContain("{{");
        });
    }

    private static List<MailTemplate> seededTemplates() throws Exception {
        final NodeList inserts = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(CHANGELOG.toFile())
                .getElementsByTagName("insert");
        final List<MailTemplate> templates = new ArrayList<>();
        for (int index = 0; index < inserts.getLength(); index++) {
            final NodeList columns = ((Element) inserts.item(index)).getElementsByTagName("column");
            final Map<String, String> values = new HashMap<>();
            for (int column = 0; column < columns.getLength(); column++) {
                final Element element = (Element) columns.item(column);
                values.put(element.getAttribute("name"), element.hasAttribute("value")
                        ? element.getAttribute("value") : element.getTextContent());
            }
            templates.add(new MailTemplate(values.get("template_key"), Locale.forLanguageTag(values.get("locale")),
                    values.get("subject"), values.get("body")));
        }
        return templates;
    }
}
