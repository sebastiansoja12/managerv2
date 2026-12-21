package com.warehouse.qrcode;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPartyDto;

@SpringBootTest(classes = QrCodeGeneratorControllerIntegrationTest.QrCodeControllerTestConfiguration.class,
        webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class QrCodeGeneratorControllerIntegrationTest {

    @ComponentScan(basePackages = { "com.warehouse.qrcode" })
    @EnableAutoConfiguration(excludeName = {
            "org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration",
            "org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration",
            "org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration",
            "org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration"})
    public static class QrCodeControllerTestConfiguration {
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShipmentApiService shipmentApiService;

    @MockitoBean
    private OperatorConfigurationApiService operatorConfigurationApiService;

    @Test
    void shouldGenerateLabelForShipment() throws Exception {
        final Long shipmentId = 1L;
        final ShipmentPartyDto party = new ShipmentPartyDto("Jan", "Kowalski", "jan@test.pl", "123456789",
                "Katowice", "40-000", "Mariacka 1", "PL");
        when(shipmentApiService.getShipmentDocument(any())).thenReturn(new ShipmentDocumentDto(
                new ShipmentId(shipmentId), null, null, "INP000000001", null, party, party, null, null, null));

        mockMvc.perform(get("/v1/api/qrcodes/{id}", shipmentId).contextPath("/v1/api"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string("Content-Disposition", startsWith("attachment; filename=\"1_")))
                .andExpect(header().string("Content-Disposition", endsWith(".pdf\"")));
    }
}
