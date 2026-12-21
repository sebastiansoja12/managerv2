package com.warehouse.auth;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.configuration.JwtProvider;
import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.auth.application.service.JwtService;
import com.warehouse.auth.application.service.JwtServiceImpl;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import java.util.Date;
import io.micrometer.common.util.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
public class JwtServiceTest {

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private DepartmentServicePort departmentServicePort;

    private JwtService jwtService;


    private final Long EXPIRATION = 86400000L;

    @BeforeEach
    void setup() {
        doReturn(TestJwtKeys.privateKey()).when(jwtProvider).getPrivateKey();
        doReturn(TestJwtKeys.publicKey()).when(jwtProvider).getPublicKey();
        jwtService = new JwtServiceImpl(jwtProvider);
        lenient().doReturn("manager-v2").when(jwtProvider).getIssuer();
        lenient().doReturn("manager-v2-gui").when(jwtProvider).getAudience();
    }

    @Test
    void shouldGenerateToken() {
        final OrganizationUser user = user(new UserId(1L), "s-soja", OrganizationUser.Role.USER);

        doReturn(EXPIRATION)
                .when(jwtProvider)
                .getExpiration();

        final String jwtToken = jwtService.generateToken(user);

        assertTrue(StringUtils.isNotEmpty(jwtToken));
        assertTrue(jwtToken.startsWith("eyJhbGciOiJSUzI1NiJ9"));
    }

    @Test
    void shouldCheckIfTokenIsValid() {
        final OrganizationUser user = user(new UserId(2L), "test", OrganizationUser.Role.ADMIN);
        user.setDeleted(false);

        doReturn(EXPIRATION)
                .when(jwtProvider)
                .getExpiration();

        final String jwtToken = jwtService.generateToken(user);

        final boolean isValid = jwtService.isTokenValid(jwtToken, user);

        assertTrue(isValid);
    }

    @Test
    void shouldTokenBeInvalid() {
        final OrganizationUser user = user(new UserId(3L), "test", OrganizationUser.Role.USER);

        doReturn(-1L)
                .when(jwtProvider)
                .getExpiration();

        final String jwtToken = jwtService.generateToken(user);

        final Executable executable = () -> jwtService.isTokenValid(jwtToken, user);
        final ExpiredJwtException exception = assertThrows(ExpiredJwtException.class, executable);
        assertTrue(exception.getMessage().startsWith("JWT expired at"));
    }

    @Test
    void shouldExtractUsernameFromJwt() {
        final OrganizationUser user = user(new UserId(4L), "test", OrganizationUser.Role.ADMIN);
        doReturn(EXPIRATION)
                .when(jwtProvider)
                .getExpiration();

        final String jwtToken = jwtService.generateToken(user);
        final String username = jwtService.extractUsername(jwtToken);
        assertEquals("test", username);
    }

    @Test
    void shouldRejectTokenSignedWithSharedSecret() {
        final OrganizationUser user = user(new UserId(5L), "test", OrganizationUser.Role.USER);
        final String forgedToken = Jwts.builder()
                .setSubject("test")
                .setIssuer("manager-v2")
                .setAudience("manager-v2-gui")
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(Keys.hmacShaKeyFor(TestJwtKeys.KEY_PAIR.getPublic().getEncoded()), SignatureAlgorithm.HS256)
                .compact();

        assertThrows(JwtException.class, () -> jwtService.isTokenValid(forgedToken, user));
    }

    @Test
    void shouldRejectTokenSignedWithForeignPrivateKey() {
        final OrganizationUser user = user(new UserId(6L), "test", OrganizationUser.Role.USER);
        final String foreignToken = Jwts.builder()
                .setSubject("test")
                .setIssuer("manager-v2")
                .setAudience("manager-v2-gui")
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(TestJwtKeys.OTHER_KEY_PAIR.getPrivate(), SignatureAlgorithm.RS256)
                .compact();

        assertThrows(SignatureException.class, () -> jwtService.isTokenValid(foreignToken, user));
    }

    @Test
    void shouldRejectKeysThatAreNotAPair() {
        final JwtProvider mismatched = new JwtProvider();
        mismatched.setPrivateKey(TestJwtKeys.privateKey());
        mismatched.setPublicKey(TestJwtKeys.otherPublicKey());

        assertThrows(IllegalStateException.class, () -> new JwtServiceImpl(mismatched));
    }

    @Test
    void shouldNotExposeKeysInToString() {
        final JwtProvider provider = new JwtProvider();
        provider.setPrivateKey(TestJwtKeys.privateKey());
        provider.setPublicKey(TestJwtKeys.publicKey());

        assertFalse(provider.toString().contains(TestJwtKeys.privateKey()));
        assertFalse(provider.toString().contains("Key"));
    }

    private OrganizationUser user(final UserId userId, final String username, final OrganizationUser.Role role) {
        final OrganizationUser user = OrganizationUser.of(userId, username, "test", "Test", "Test", "test@test.pl", role,
                new DepartmentId(10L), "");
        user.assignOperator(OperatorId.of(10001L));
        return user;
    }
}
