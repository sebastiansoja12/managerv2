package com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.organisationstructure.announcement.application.port.primary.AnnouncementPort;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.PublishAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.ReviseAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.result.AnnouncementResult;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementStatus;
import com.warehouse.organisationstructure.announcement.domain.exception.AnnouncementNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class PlatformAnnouncementControllerTest {

    private static final Instant NOW = Instant.parse("2026-10-17T10:00:00Z");

    private final AnnouncementPort announcementPort = mock(AnnouncementPort.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        final DefaultFormattingConversionService conversionService = new DefaultFormattingConversionService();
        conversionService.addConverter(new AnnouncementIdPathConverter());
        mockMvc = standaloneSetup(new PlatformAnnouncementController(announcementPort))
                .setControllerAdvice(new ExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter())
                .setConversionService(conversionService)
                .build();
    }

    @Test
    void shouldListAnnouncementsWithStatus() throws Exception {
        when(announcementPort.findAll()).thenReturn(List.of(result(AnnouncementStatus.SCHEDULED)));

        mockMvc.perform(get("/platform/announcements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("SCHEDULED"))
                .andExpect(jsonPath("$[0].targetOperatorIds[0]").value(20))
                .andExpect(jsonPath("$[0].targetRoles[0]").value("ADMIN"));
    }

    @Test
    void shouldPublishTargetedAnnouncement() throws Exception {
        when(announcementPort.publish(any())).thenReturn(result(AnnouncementStatus.SCHEDULED));

        mockMvc.perform(post("/platform/announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Przestój","message":"Planowany przestój","severity":"warning",
                                 "validFrom":"2026-10-17T20:00:00Z","validTo":"2026-10-17T22:00:00Z",
                                 "targetOperatorIds":[20],"targetRoles":["ADMIN"]}
                                """))
                .andExpect(status().isCreated());

        final ArgumentCaptor<PublishAnnouncementCommand> command =
                ArgumentCaptor.forClass(PublishAnnouncementCommand.class);
        verify(announcementPort).publish(command.capture());
        assertThat(command.getValue().draft().severity()).isEqualTo(AnnouncementSeverity.WARNING);
        assertThat(command.getValue().draft().targetOperatorIds()).containsExactly(OperatorId.of(20L));
        assertThat(command.getValue().draft().validFrom()).isEqualTo(Instant.parse("2026-10-17T20:00:00Z"));
    }

    @Test
    void shouldReviseAnnouncementIdentifiedByPath() throws Exception {
        when(announcementPort.revise(any())).thenReturn(result(AnnouncementStatus.ACTIVE));

        mockMvc.perform(put("/platform/announcements/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Nowa treść\"}"))
                .andExpect(status().isOk());

        final ArgumentCaptor<ReviseAnnouncementCommand> command =
                ArgumentCaptor.forClass(ReviseAnnouncementCommand.class);
        verify(announcementPort).revise(command.capture());
        assertThat(command.getValue().announcementId()).isEqualTo(AnnouncementId.of(7L));
        assertThat(command.getValue().draft().message()).isEqualTo("Nowa treść");
    }

    @Test
    void shouldRejectBlankMessage() throws Exception {
        mockMvc.perform(post("/platform/announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"  \"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(announcementPort);
    }

    @Test
    void shouldRejectUnknownSeverity() throws Exception {
        mockMvc.perform(post("/platform/announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Test\",\"severity\":\"PANIC\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingUnknownAnnouncement() throws Exception {
        doThrow(new AnnouncementNotFoundException(AnnouncementId.of(9L))).when(announcementPort)
                .delete(AnnouncementId.of(9L));

        mockMvc.perform(delete("/platform/announcements/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.properties.code").value("ANNOUNCEMENT_NOT_FOUND"));
    }

    private AnnouncementResult result(final AnnouncementStatus status) {
        return new AnnouncementResult(AnnouncementId.of(1L), null, "Przyszłe ogłoszenie", AnnouncementSeverity.INFO,
                status, NOW.plusSeconds(60), null, Set.of(OperatorId.of(20L)), Set.of("ADMIN"), "owner", NOW, NOW);
    }
}
