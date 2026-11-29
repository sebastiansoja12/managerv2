package com.warehouse.voronoi.mapper;

import com.warehouse.dto.CoordinatesDto;
import com.warehouse.voronoi.domain.model.Coordinates;
import com.warehouse.voronoi.infrastructure.adapter.primary.mapper.AddressRequestMapper;
import com.warehouse.voronoi.infrastructure.adapter.primary.mapper.AddressRequestMapperImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

public class DepartmentAddressDepartmentRequestValidatorTest {

    private AddressRequestMapper requestMapper;

    @BeforeEach
    void setup() {
        requestMapper = new AddressRequestMapperImpl();
    }

    @Test
    void shouldMap() {
        final CoordinatesDto coordinatesDto = CoordinatesDto.builder()
                .lat(50.01)
                .lon(50.02)
                .build();
        final Coordinates coordinates = requestMapper.map(coordinatesDto);
        assertAll(
                () -> assertThat(coordinates.lat()).isEqualTo(coordinatesDto.getLat()),
                () -> assertThat(coordinates.lon()).isEqualTo(coordinatesDto.getLon())
        );
    }
}
