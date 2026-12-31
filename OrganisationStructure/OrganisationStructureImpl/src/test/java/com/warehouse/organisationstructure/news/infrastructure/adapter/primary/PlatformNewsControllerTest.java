package com.warehouse.organisationstructure.news.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.organisationstructure.news.application.port.primary.NewsPort;
import com.warehouse.organisationstructure.news.application.port.primary.command.CreateNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.result.NewsResult;
import com.warehouse.organisationstructure.news.domain.NewsFixture;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;
import com.warehouse.organisationstructure.news.domain.exception.NewsIncompleteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class PlatformNewsControllerTest {

    private static final NewsId NEWS_ID = NewsId.of(5L);

    private static final Instant NOW = Instant.parse("2026-12-31T10:00:00Z");

    private final NewsPort newsPort = mock(NewsPort.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        final DefaultFormattingConversionService conversionService = new DefaultFormattingConversionService();
        conversionService.addConverter(new NewsIdPathConverter());
        mockMvc = standaloneSetup(new PlatformNewsController(newsPort))
                .setControllerAdvice(new ExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter())
                .setConversionService(conversionService)
                .build();
    }

    @Test
    void shouldListDraftsWithEveryLanguage() throws Exception {
        when(newsPort.findAll()).thenReturn(List.of(new NewsResult(NEWS_ID, NewsStatus.DRAFT,
                NewsFixture.withoutGerman("Szkic"), null, NOW, NOW)));

        mockMvc.perform(get("/platform/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].newsId.value").value("5"))
                .andExpect(jsonPath("$[0].status").value("DRAFT"))
                .andExpect(jsonPath("$[0].translations.length()").value(3));
    }

    @Test
    void shouldCreateDraftAndReturnItsId() throws Exception {
        when(newsPort.create(any())).thenReturn(NEWS_ID);

        mockMvc.perform(post("/platform/news")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"translations":[{"language":"PL","title":"Tytuł","body":"Treść"}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value("5"));

        final ArgumentCaptor<CreateNewsCommand> command = ArgumentCaptor.forClass(CreateNewsCommand.class);
        verify(newsPort).create(command.capture());
        assertThat(command.getValue().translations().in(NewsLanguage.PL).title()).isEqualTo("Tytuł");
        assertThat(command.getValue().translations().isComplete()).isFalse();
    }

    @Test
    void shouldPublishAndWithdraw() throws Exception {
        changeStatus("PUBLISHED").andExpect(status().isNoContent());
        changeStatus("DRAFT").andExpect(status().isNoContent());

        verify(newsPort).publish(NEWS_ID);
        verify(newsPort).withdraw(NEWS_ID);
    }

    @Test
    void shouldReturnConflictWhenNewsIsIncomplete() throws Exception {
        doThrow(new NewsIncompleteException()).when(newsPort).publish(NEWS_ID);

        changeStatus("PUBLISHED")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.properties.code").value("NEWS_INCOMPLETE"));
    }

    @Test
    void shouldDeleteNews() throws Exception {
        mockMvc.perform(delete("/platform/news/5")).andExpect(status().isNoContent());

        verify(newsPort).delete(NEWS_ID);
    }

    private ResultActions changeStatus(final String newsStatus) throws Exception {
        return mockMvc.perform(put("/platform/news/5/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"" + newsStatus + "\"}"));
    }
}
