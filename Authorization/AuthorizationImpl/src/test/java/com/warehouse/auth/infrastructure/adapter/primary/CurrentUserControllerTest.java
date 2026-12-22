package com.warehouse.auth.infrastructure.adapter.primary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.application.port.primary.CurrentUserAuthenticationPort;
import com.warehouse.auth.application.port.primary.UserPort;
import com.warehouse.auth.infrastructure.adapter.primary.mapper.ResponseMapper;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class CurrentUserControllerTest {

    private CurrentUserAuthenticationPort currentUserAuthenticationPort;

    private UserPort userPort;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        currentUserAuthenticationPort = mock(CurrentUserAuthenticationPort.class);
        userPort = mock(UserPort.class);
        final CurrentUserController controller = new CurrentUserController(
                currentUserAuthenticationPort,
                userPort,
                mock(PasswordEncoder.class),
                new ResponseMapper());
        mockMvc = standaloneSetup(controller).build();
    }

    @Test
    void shouldReportApiKeyPresenceWithoutExposingStoredKey() throws Exception {
        final UserId userId = new UserId(17L);
        final DepartmentId departmentId = new DepartmentId(11L);
        final OrganizationUser user = OrganizationUser.of(userId, "profile-user", "password", "Profile", "User",
                "profile@example.com", OrganizationUser.Role.USER, departmentId, "mgr_existing-key");
        user.changeLanguage("pl");
        user.assignOperator(new OperatorId(1L));
        when(currentUserAuthenticationPort.getCurrentUser()).thenReturn(user);
        when(userPort.getDepartmentCode(departmentId)).thenReturn(new DepartmentCode("KT1"));
        when(currentUserAuthenticationPort.getActingDepartmentCode(user, Optional.empty()))
                .thenReturn(new DepartmentCode("KT1"));

        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.apiKey").doesNotExist())
                .andExpect(jsonPath("$.hasApiKey").value(false));

        user.issueApiKey("issued-key-hash", Instant.now());

        mockMvc.perform(get("/auth/me"))
                .andExpect(jsonPath("$.apiKey").doesNotExist())
                .andExpect(jsonPath("$.hasApiKey").value(true));
    }

    @Test
    void shouldRegenerateApiKeyForCurrentUserWithoutCachingTheSecret() throws Exception {
        final UserId userId = new UserId(17L);
        final OrganizationUser user = user(userId);
        when(currentUserAuthenticationPort.getCurrentUser()).thenReturn(user);
        when(userPort.regenerateApiKey(userId)).thenReturn("mgr_generated-key");

        mockMvc.perform(post("/auth/me/api-key"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.apiKey").value("mgr_generated-key"));

        verify(userPort).regenerateApiKey(userId);
    }

    @Test
    void shouldDeleteApiKeyForCurrentUser() throws Exception {
        final UserId userId = new UserId(17L);
        final OrganizationUser user = user(userId);
        when(currentUserAuthenticationPort.getCurrentUser()).thenReturn(user);

        mockMvc.perform(delete("/auth/me/api-key"))
                .andExpect(status().isNoContent());

        verify(userPort).deleteApiKey(userId);
    }

    @Test
    void shouldReturnActingDepartmentNextToHomeDepartment() throws Exception {
        final DepartmentId departmentId = new DepartmentId(11L);
        final OrganizationUser user = OrganizationUser.of(new UserId(18L), "superadmin", "password", "Super", "Admin",
                "super@example.com", OrganizationUser.Role.SUPERADMIN, departmentId, null);
        user.assignOperator(new OperatorId(1L));
        when(currentUserAuthenticationPort.getCurrentUser()).thenReturn(user);
        when(userPort.getDepartmentCode(departmentId)).thenReturn(new DepartmentCode("KT1"));
        when(currentUserAuthenticationPort.getActingDepartmentCode(user, Optional.of(new DepartmentCode("WAW"))))
                .thenReturn(new DepartmentCode("WAW"));

        mockMvc.perform(get("/auth/me").header("X-Acting-Department", "WAW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentCode").value("WAW"))
                .andExpect(jsonPath("$.homeDepartmentCode").value("KT1"));
    }
    @Test
    void shouldRevealCurrentUsersApiKeyWithoutCaching() throws Exception {
        final UserId userId = new UserId(17L);
        final OrganizationUser user = user(userId);
        when(currentUserAuthenticationPort.getCurrentUser()).thenReturn(user);
        when(userPort.revealApiKey(userId)).thenReturn("raw-api-secret");

        mockMvc.perform(post("/auth/me/api-key/reveal"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.apiKey").value("raw-api-secret"));

        verify(userPort).revealApiKey(userId);
    }

    private OrganizationUser user(final UserId userId) {
        return OrganizationUser.of(userId, "profile-user", "password", "Profile", "User", "profile@example.com",
                OrganizationUser.Role.USER, new DepartmentId(11L), null);
    }
}
