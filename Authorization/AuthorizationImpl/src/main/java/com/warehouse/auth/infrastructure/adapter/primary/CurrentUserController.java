package com.warehouse.auth.infrastructure.adapter.primary;

import com.warehouse.auth.domain.service.PasswordPolicy;
import com.warehouse.auth.domain.vo.FullNameChangeCommand;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.auth.domain.vo.Impersonation;
import com.warehouse.auth.infrastructure.adapter.secondary.filter.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.auth.application.port.primary.CurrentUserAuthenticationPort;
import com.warehouse.auth.application.port.primary.UserPort;
import com.warehouse.auth.infrastructure.adapter.primary.mapper.ResponseMapper;
import com.warehouse.auth.infrastructure.dto.ChangeLanguageRequestDto;
import com.warehouse.auth.infrastructure.dto.ChangePasswordRequestDto;
import com.warehouse.auth.infrastructure.dto.CurrentUserProfileDto;
import com.warehouse.auth.infrastructure.dto.FullNameRequestApiDto;
import com.warehouse.auth.infrastructure.dto.GeneratedApiKeyResponseDto;
import com.warehouse.auth.infrastructure.dto.ImpersonationDto;

@RestController
@RequestMapping("/auth/me")
@AccessUserControl
public class CurrentUserController {

    private final CurrentUserAuthenticationPort currentUserAuthenticationPort;

    private final UserPort userPort;

    private final PasswordEncoder passwordEncoder;

    private final ResponseMapper responseMapper;

    private final ActingDepartmentHeader actingDepartmentHeader = new ActingDepartmentHeader();

    private final PasswordPolicy passwordPolicy = new PasswordPolicy();

    public CurrentUserController(final CurrentUserAuthenticationPort currentUserAuthenticationPort,
                                 final UserPort userPort,
                                 final PasswordEncoder passwordEncoder,
                                 final ResponseMapper responseMapper) {
        this.currentUserAuthenticationPort = currentUserAuthenticationPort;
        this.userPort = userPort;
        this.passwordEncoder = passwordEncoder;
        this.responseMapper = responseMapper;
    }

    @GetMapping
    public ResponseEntity<?> getCurrentUser(
            @RequestHeader(value = ActingDepartmentHeader.NAME, required = false) final String actingDepartment) {
        final OrganizationUser user = currentUserAuthenticationPort.getCurrentUser();
        final DepartmentCode actingDepartmentCode = currentUserAuthenticationPort.getActingDepartmentCode(user,
                actingDepartmentHeader.fromValue(actingDepartment));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(responseMapper.mapCurrentUser(user,
                actingDepartmentCode, userPort.getDepartmentCode(user.getDepartmentId())));
    }

    @GetMapping("/impersonation")
    public ResponseEntity<ImpersonationDto> getImpersonation(final HttpServletRequest request) {
        if (request.getAttribute(JwtAuthenticationFilter.IMPERSONATION_ATTRIBUTE) instanceof final Impersonation impersonation) {
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(new ImpersonationDto(impersonation.platformOwnerId().value(),
                            impersonation.platformOwnerUsername()));
        }
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(@RequestBody final ChangePasswordRequestDto request) {
        if (request == null || isBlank(request.currentPassword()) || isBlank(request.newPassword())) {
            return ResponseEntity.badRequest().body("Current password and new password are required");
        }

        final OrganizationUser user = currentUserAuthenticationPort.getCurrentUser();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body("Current password is incorrect");
        }

        if (!passwordPolicy.isAcceptable(request.newPassword(), user.getUsername())) {
            return ResponseEntity.badRequest().body("New password must have between " + PasswordPolicy.MIN_LENGTH
                    + " characters and " + PasswordPolicy.MAX_BYTES + " bytes and differ from the username");
        }

        userPort.changePassword(user.getUserId(), passwordEncoder.encode(request.newPassword()));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/fullnames")
    public ResponseEntity<?> changeFullName(@RequestBody final FullNameRequestApiDto request) {
        final OrganizationUser user = currentUserAuthenticationPort.getCurrentUser();
        final FullNameChangeCommand fullNameChangeCommand = new FullNameChangeCommand(request.firstName(),
                request.lastName(), user.getUserId());
        userPort.changeFullName(fullNameChangeCommand);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/language")
    public ResponseEntity<?> changeLanguage(@RequestBody final ChangeLanguageRequestDto request) {
        if (request == null || isBlank(request.language()) || !isSupportedLanguage(request.language())) {
            return ResponseEntity.badRequest().body("Supported language is required");
        }

        final OrganizationUser user = currentUserAuthenticationPort.getCurrentUser();
        userPort.changeLanguage(user.getUserId(), request.language());
        final OrganizationUser changedUser = userPort.findUser(user.getUserId());
        return ResponseEntity.ok(map(changedUser));
    }

    @PostMapping("/api-key")
    public ResponseEntity<GeneratedApiKeyResponseDto> regenerateApiKey() {
        final OrganizationUser user = currentUserAuthenticationPort.getCurrentUser();
        final String apiKey = userPort.regenerateApiKey(user.getUserId());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new GeneratedApiKeyResponseDto(apiKey));
    }

    @PostMapping("/api-key/reveal")
    public ResponseEntity<GeneratedApiKeyResponseDto> revealApiKey() {
        final OrganizationUser user = currentUserAuthenticationPort.getCurrentUser();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new GeneratedApiKeyResponseDto(this.userPort.revealApiKey(user.getUserId())));
    }

    @DeleteMapping("/api-key")
    public ResponseEntity<Void> deleteApiKey() {
        final OrganizationUser user = currentUserAuthenticationPort.getCurrentUser();
        userPort.deleteApiKey(user.getUserId());
        return ResponseEntity.noContent().build();
    }

    private CurrentUserProfileDto map(final OrganizationUser user) {
        final DepartmentCode homeDepartmentCode = userPort.getDepartmentCode(user.getDepartmentId());
        return responseMapper.mapCurrentUser(user, homeDepartmentCode, homeDepartmentCode);
    }

    private boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }

    private boolean isSupportedLanguage(final String language) {
        return "pl".equals(language) || "en".equals(language) || "de".equals(language);
    }
}
