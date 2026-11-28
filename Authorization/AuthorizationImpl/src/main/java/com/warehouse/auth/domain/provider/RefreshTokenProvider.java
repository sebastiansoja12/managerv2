package com.warehouse.auth.domain.provider;

import java.time.Duration;
import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("refreshtoken")
public class RefreshTokenProvider {

    @NotNull
    private String key;

    private Duration rotationGracePeriod = Duration.ofSeconds(60);

    public RefreshTokenProvider() {
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public Duration getRotationGracePeriod() {
        return rotationGracePeriod;
    }

    public void setRotationGracePeriod(final Duration rotationGracePeriod) {
        this.rotationGracePeriod = rotationGracePeriod;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RefreshTokenProvider other)) {
            return false;
        }
        return Objects.equals(key, other.key)
                && Objects.equals(rotationGracePeriod, other.rotationGracePeriod);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, rotationGracePeriod);
    }

    @Override
    public String toString() {
        return "RefreshTokenProvider(key=" + key
                + ", rotationGracePeriod=" + rotationGracePeriod + ")";
    }
}
