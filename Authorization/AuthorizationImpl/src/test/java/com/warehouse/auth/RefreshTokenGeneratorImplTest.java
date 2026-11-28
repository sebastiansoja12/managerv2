package com.warehouse.auth;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.service.RefreshTokenGeneratorImpl;
import com.warehouse.commonassets.identificator.DepartmentId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class RefreshTokenGeneratorImplTest {

    private RefreshTokenGeneratorImpl refreshTokenGenerator;

    @BeforeEach
    void setup() {
        refreshTokenGenerator = new RefreshTokenGeneratorImpl();
    }

    @Test
    void shouldGenerateUniqueUrlSafeTokenIndependentOfUserData() {
        final OrganizationUser user = OrganizationUser.of(null, "s-soja", "test", "Sebastian", "Soja", "sebastian5152@wp.pl", OrganizationUser.Role.USER,
                new DepartmentId(10L), "");
        final String firstToken = refreshTokenGenerator.generateToken(user);
        final String secondToken = refreshTokenGenerator.generateToken(user);
        assertThat(firstToken).hasSize(43).matches("[A-Za-z0-9_-]+");
        assertThat(firstToken).isNotEqualTo(secondToken);
        assertThat(firstToken).doesNotContain("test", "s-soja");
    }
}
