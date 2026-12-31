package com.warehouse.organisationstructure.news.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.organisationstructure.news.application.port.primary.NewsPort;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsPage;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsResult;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.exception.NewsNotFoundException;
import com.warehouse.organisationstructure.news.domain.vo.NewsPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class PublicNewsControllerTest {

    private static final NewsId NEWS_ID = NewsId.of(396_400_000_000_000_123L);

    private static final PublishedNewsResult NEWS = new PublishedNewsResult(NEWS_ID, "News", "Body",
            Instant.parse("2026-12-31T10:00:00Z"));

    private final NewsPort newsPort = mock(NewsPort.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        final DefaultFormattingConversionService conversionService = new DefaultFormattingConversionService();
        conversionService.addConverter(new NewsIdPathConverter());
        mockMvc = standaloneSetup(new PublicNewsController(newsPort))
                .setControllerAdvice(new ExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter())
                .setConversionService(conversionService)
                .build();
    }

    @Test
    void shouldReturnPublishedNewsWithExactIdAndCache() throws Exception {
        when(newsPort.findPublished(NewsLanguage.EN, new NewsPage(0, 3)))
                .thenReturn(new PublishedNewsPage(List.of(NEWS), 0, 3, 4));

        mockMvc.perform(get("/public/news?language=EN&size=3"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "max-age=60, public"))
                .andExpect(jsonPath("$.items[0].newsId.value").value("396400000000000123"))
                .andExpect(jsonPath("$.items[0].title").value("News"))
                .andExpect(jsonPath("$.items[0].status").doesNotExist())
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void shouldReturnNotFoundForUnpublishedNews() throws Exception {
        when(newsPort.findPublished(NEWS_ID, NewsLanguage.PL)).thenThrow(new NewsNotFoundException(NEWS_ID));

        mockMvc.perform(get("/public/news/" + NEWS_ID.value()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.properties.code").value("NEWS_NOT_FOUND"));
    }

    @Test
    void shouldRejectInvalidParameters() throws Exception {
        mockMvc.perform(get("/public/news?size=51")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/public/news?language=FR")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/public/news/abc")).andExpect(status().isBadRequest());

        verifyNoInteractions(newsPort);
    }
}
