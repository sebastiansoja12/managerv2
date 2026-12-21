package com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.organisationstructure.announcement.application.port.primary.AnnouncementPort;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary.api.AnnouncementRequest;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary.api.PlatformAnnouncementResponse;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary.mapper.AnnouncementResponseMapper;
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
@RequestMapping("/platform/announcements")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class PlatformAnnouncementController {

    private final AnnouncementPort announcementPort;

    public PlatformAnnouncementController(final AnnouncementPort announcementPort) {
        this.announcementPort = announcementPort;
    }

    @GetMapping
    public ResponseEntity<List<PlatformAnnouncementResponse>> findAll() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(announcementPort.findAll()
                        .stream()
                        .map(AnnouncementResponseMapper::toPlatformResponse)
                        .toList());
    }

    @PostMapping
    public ResponseEntity<PlatformAnnouncementResponse> create(@Valid @RequestBody final AnnouncementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AnnouncementResponseMapper.toPlatformResponse(
                        announcementPort.publish(AnnouncementResponseMapper.toPublishCommand(request))));
    }

    @PutMapping("/{announcementId}")
    public ResponseEntity<PlatformAnnouncementResponse> update(@PathVariable final AnnouncementId announcementId,
                                                               @Valid @RequestBody final AnnouncementRequest request) {
        return ResponseEntity.ok(AnnouncementResponseMapper.toPlatformResponse(
                announcementPort.revise(AnnouncementResponseMapper.toReviseCommand(announcementId, request))));
    }

    @DeleteMapping("/{announcementId}")
    public ResponseEntity<Void> delete(@PathVariable final AnnouncementId announcementId) {
        announcementPort.delete(announcementId);
        return ResponseEntity.noContent().build();
    }
}
