package com.warehouse.auth.configuration;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


@EntityScan(basePackages = { "com.warehouse.auth"})
@EnableJpaRepositories(basePackages = { "com.warehouse.auth"})
@EnableConfigurationProperties({JwtProvider.class, RefreshTokenProvider.class, ApiKeyProvider.class})
public class AuthTestConfiguration {

}
