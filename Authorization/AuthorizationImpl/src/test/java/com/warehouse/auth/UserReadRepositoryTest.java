package com.warehouse.auth;

import com.github.springtestdbunit.TransactionDbUnitTestExecutionListener;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

import com.github.springtestdbunit.annotation.DatabaseSetup;
import com.warehouse.auth.configuration.AuthTestConfiguration;
import com.warehouse.auth.infrastructure.adapter.secondary.UserReadRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ContextConfiguration(classes = AuthTestConfiguration.class)
@TestExecutionListeners({DependencyInjectionTestExecutionListener.class, TransactionDbUnitTestExecutionListener.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DatabaseSetup("/dataset/user_repository.xml")
public class UserReadRepositoryTest {

    @Autowired
    private UserReadRepository repository;

    @Test
    void shouldFindByUsername() {
        final String username = "s-soja";
        final Optional<UserEntity> user = repository.findByUsername(username);
        assertTrue(user.isPresent());
    }

    @Test
    void shouldNotFindByUsername() {
        final String username = "fakeUser";
        final Optional<UserEntity> user = repository.findByUsername(username);
        assertTrue(user.isEmpty());
    }

}
