package com.warehouse.organisationstructure.news.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.application.port.primary.NewsPort;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.vo.NewsPage;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.PublishedNewsPageResponse;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.PublishedNewsResponse;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.mapper.NewsApiMapper;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/public/news")
public class PublicNewsController {

    private static final CacheControl PUBLIC_CACHE = CacheControl.maxAge(Duration.ofSeconds(60)).cachePublic();

    private final NewsPort newsPort;

    public PublicNewsController(final NewsPort newsPort) {
        this.newsPort = newsPort;
    }

    @GetMapping
    public ResponseEntity<PublishedNewsPageResponse> findPublished(
            @RequestParam(defaultValue = "PL") final NewsLanguage language,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "10") final int size) {
        return ResponseEntity.ok()
                .cacheControl(PUBLIC_CACHE)
                .body(NewsApiMapper.toResponse(newsPort.findPublished(language, new NewsPage(page, size))));
    }

    @GetMapping("/{newsId}")
    public ResponseEntity<PublishedNewsResponse> findPublished(
            @PathVariable final NewsId newsId,
            @RequestParam(defaultValue = "PL") final NewsLanguage language) {
        return ResponseEntity.ok()
                .cacheControl(PUBLIC_CACHE)
                .body(NewsApiMapper.toResponse(newsPort.findPublished(newsId, language)));
    }
}
