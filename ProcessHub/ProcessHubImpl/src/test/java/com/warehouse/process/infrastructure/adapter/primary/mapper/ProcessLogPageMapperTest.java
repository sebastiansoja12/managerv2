package com.warehouse.process.infrastructure.adapter.primary.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import com.warehouse.process.ProcessHubTestFixtures;
import com.warehouse.process.application.port.primary.query.FindProcessLogsQuery;
import com.warehouse.process.application.port.primary.query.ProcessLogSortField;
import com.warehouse.process.application.port.primary.result.ProcessLogPage;
import com.warehouse.process.infrastructure.adapter.primary.api.ProcessLogResponseApi;

class ProcessLogPageMapperTest {

    @Test
    void shouldMapPageableToQuery() {
        final FindProcessLogsQuery query = ProcessLogPageMapper.map(
                PageRequest.of(2, 20, Sort.by(Sort.Direction.ASC, "modifiedAt")));

        assertThat(query).isEqualTo(new FindProcessLogsQuery(2, 20, ProcessLogSortField.MODIFIED_AT, true));
    }

    @Test
    void shouldDefaultToNewestFirstWhenUnsorted() {
        final FindProcessLogsQuery query = ProcessLogPageMapper.map(PageRequest.of(0, 20));

        assertThat(query).isEqualTo(new FindProcessLogsQuery(0, 20, ProcessLogSortField.CREATED_AT, false));
    }

    @Test
    void shouldRejectUnsupportedSortProperty() {
        final PageRequest pageable = PageRequest.of(0, 20, Sort.by("request"));

        assertThatThrownBy(() -> ProcessLogPageMapper.map(pageable)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void shouldRejectTooLargePage() {
        final PageRequest pageable = PageRequest.of(0, 101);

        assertThatThrownBy(() -> ProcessLogPageMapper.map(pageable)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void shouldMapResultToSpringPage() {
        final ProcessLogPage result = new ProcessLogPage(
                List.of(ProcessHubTestFixtures.processLog().snapshot()), 1, 20, 21);

        final Page<ProcessLogResponseApi> page = ProcessLogPageMapper.map(result, userId -> "user");

        assertThat(page.getNumber()).isEqualTo(1);
        assertThat(page.getSize()).isEqualTo(20);
        assertThat(page.getTotalElements()).isEqualTo(21);
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).deviceInformation().username()).isEqualTo("user");
    }
}
