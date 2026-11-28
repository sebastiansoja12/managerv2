package com.warehouse.routetracker.domain.service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JsonToStringServiceImpl implements JsonToStringService {

    private static final Logger log = LoggerFactory.getLogger(JsonToStringServiceImpl.class);

    private final JsonMapper mapper = JsonMapper.builder().configureForJackson2().build();

    @Override
    public String convertToString(Object t) {
        try {
            return mapper.writeValueAsString(t);
        } catch (JacksonException e) {
            log.error(e.getMessage());
            return null;
        }
    }
}
