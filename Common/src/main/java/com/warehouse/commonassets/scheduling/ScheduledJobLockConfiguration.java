package com.warehouse.commonassets.scheduling;

import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class ScheduledJobLockConfiguration {

    @Bean
    public ScheduledJobLock scheduledJobLock(final JdbcTemplate jdbcTemplate) {
        return new ScheduledJobLock(jdbcTemplate, System.getenv().getOrDefault("HOSTNAME", "local") + ":"
                + UUID.randomUUID());
    }
}
