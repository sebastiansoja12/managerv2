package com.warehouse.returning.configuration;

import com.warehouse.returning.domain.vo.DepartmentId;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Override
    public void addFormatters(final FormatterRegistry registry) {
        registry.addConverter(String.class, DepartmentId.class,
                source -> new DepartmentId(Long.valueOf(source)));
    }
}
