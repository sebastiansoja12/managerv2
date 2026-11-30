package com.warehouse.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

import com.github.springtestdbunit.TransactionDbUnitTestExecutionListener;
import com.github.springtestdbunit.annotation.DatabaseSetup;
import com.warehouse.auth.configuration.AuthTestConfiguration;
import com.warehouse.auth.infrastructure.adapter.secondary.RefreshTokenReadRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.RefreshTokenEntity;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ContextConfiguration(classes = AuthTestConfiguration.class)
@TestExecutionListeners({DependencyInjectionTestExecutionListener.class, TransactionDbUnitTestExecutionListener.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DatabaseSetup("/dataset/refresh_token.xml")
public class RefreshTokenReadRepositoryTest {

    @Autowired
    private RefreshTokenReadRepository repository;

    @Test
    void shouldFindByToken() {
        final String token = "12345";
        final Optional<RefreshTokenEntity> refreshToken = repository.findByToken(token);
        assertTrue(refreshToken.isPresent());
    }

    @Test
    void shouldNotFindByToken() {
        final String token = "0";
        final Optional<RefreshTokenEntity> refreshToken = repository.findByToken(token);
        assertTrue(refreshToken.isEmpty());
    }

    @Test
    void shouldDeleteByToken() {
        final String token = "12345";
        repository.deleteByToken(token);
        assertFalse(repository.findByToken(token).isPresent());
    }

    @Test
    void shouldNotDeleteByToken() {
        final String token = "12345";
        repository.deleteByToken("0");
        assertFalse(repository.findByToken(token).isEmpty());
    }

    @Test
    void shouldShortenExpiryOnly() {
        final String token = "12345";
        final LocalDateTime shortenedExpiry = LocalDateTime.now().plusSeconds(60);
        repository.shortenExpiry(token, shortenedExpiry);
        repository.shortenExpiry(token, shortenedExpiry.plusDays(1));
        assertThat(repository.findByToken(token).orElseThrow().getExpiryDate())
                .isEqualToIgnoringNanos(shortenedExpiry);
    }

    @Test
    @DirtiesContext
    public void testDeleteAllExpiredSince() {
        final LocalDateTime expiredDateTime = LocalDateTime.now().minusDays(1);

        repository.deleteAllExpiredSince(expiredDateTime);

        assertThat(repository.count()).isEqualTo(1);
    }
}
