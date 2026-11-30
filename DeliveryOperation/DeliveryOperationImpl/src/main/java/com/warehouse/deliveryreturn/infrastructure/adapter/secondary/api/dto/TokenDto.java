package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = TokenDto.TokenDtoBuilder.class)
public final class TokenDto {
    private final Long parcelId;
    private final String token;

    TokenDto(final Long parcelId, final String token) {
        this.parcelId = parcelId;
        this.token = token;
    }

    public static TokenDtoBuilder builder() {
        return new TokenDtoBuilder();
    }

    public Long getParcelId() {
        return parcelId;
    }

    public String getToken() {
        return token;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TokenDto other)) {
            return false;
        }
        return Objects.equals(parcelId, other.parcelId)
                && Objects.equals(token, other.token);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcelId, token);
    }

    @Override
    public String toString() {
        return "TokenDto(parcelId=" + parcelId
                + ", token=" + token + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class TokenDtoBuilder {

        private Long parcelId;
        private String token;

        TokenDtoBuilder() {
        }

        public TokenDtoBuilder parcelId(final Long parcelId) {
            this.parcelId = parcelId;
            return this;
        }

        public TokenDtoBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public TokenDto build() {
            return new TokenDto(parcelId, token);
        }
    }
}
