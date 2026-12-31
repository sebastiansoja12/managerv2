package com.warehouse.organisationstructure.news.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.application.port.primary.NewsPort;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.NewsIdDto;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.NewsRequest;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.NewsResponse;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.NewsStatusRequest;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.mapper.NewsApiMapper;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/platform/news")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class PlatformNewsController {

    private final NewsPort newsPort;

    public PlatformNewsController(final NewsPort newsPort) {
        this.newsPort = newsPort;
    }

    @GetMapping
    public ResponseEntity<List<NewsResponse>> findAll() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(newsPort.findAll().stream().map(NewsApiMapper::toResponse).toList());
    }

    @GetMapping("/{newsId}")
    public ResponseEntity<NewsResponse> find(@PathVariable final NewsId newsId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(NewsApiMapper.toResponse(newsPort.find(newsId)));
    }

    @PostMapping
    public ResponseEntity<NewsIdDto> create(@Valid @RequestBody final NewsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(NewsApiMapper.toDto(newsPort.create(NewsApiMapper.toCreateCommand(request))));
    }

    @PutMapping("/{newsId}")
    public ResponseEntity<Void> revise(@PathVariable final NewsId newsId,
                                       @Valid @RequestBody final NewsRequest request) {
        newsPort.revise(NewsApiMapper.toReviseCommand(newsId, request));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{newsId}/status")
    public ResponseEntity<Void> changeStatus(@PathVariable final NewsId newsId,
                                             @Valid @RequestBody final NewsStatusRequest request) {
        switch (request.status()) {
            case PUBLISHED -> newsPort.publish(newsId);
            case DRAFT -> newsPort.withdraw(newsId);
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{newsId}")
    public ResponseEntity<Void> delete(@PathVariable final NewsId newsId) {
        newsPort.delete(newsId);
        return ResponseEntity.noContent().build();
    }
}
