package com.warehouse.auth.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.McpKeyId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.BelongsToOperator;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
public class UserEntity extends BelongsToOperator implements UserDetails {

    @Id
    @Column(name = "user_id", unique = true, nullable = false)
    @AttributeOverride(name = "value", column = @Column(name = "user_id"))
    private UserId userId;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id", nullable = false))
    private DepartmentId departmentId;

    @Column(name = "language", nullable = false)
    private String language;

    @Column(name = "api_key")
    private String apiKey;

    @Column(name = "encrypted_api_key")
    private String encryptedApiKey;

    @Column(name = "api_key_issued_at")
    private Instant apiKeyIssuedAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "mcp_key_id"))
    private McpKeyId mcpKeyId;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_role_permissions",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id", referencedColumnName = "id")
    )
    private Set<RolePermissionEntity> permissions = new HashSet<>();

    @Column(name = "deleted", nullable = false)
    private Boolean deleted;

    @Column(name = "initial", nullable = false)
    private Boolean initial;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserEntity() {
    }

    public UserEntity(final UserId userId,
                      final String username,
                      final String password,
                      final String firstName,
                      final String lastName,
                      final String email,
                      final Role role,
                      final DepartmentId departmentId,
                      final String language,
                      final String apiKey,
                      final String encryptedApiKey,
                      final Instant apiKeyIssuedAt,
                      final McpKeyId mcpKeyId,
                      final Set<RolePermissionEntity> permissions,
                      final Boolean deleted,
                      final Boolean initial,
                      final Instant createdAt,
                      final Instant updatedAt) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.departmentId = departmentId;
        this.language = language;
        this.apiKey = apiKey;
        this.encryptedApiKey = encryptedApiKey;
        this.apiKeyIssuedAt = apiKeyIssuedAt;
        this.mcpKeyId = mcpKeyId;
        this.permissions = permissions;
        this.deleted = deleted;
        this.initial = initial;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {

		final Set<SimpleGrantedAuthority> authorities = new HashSet<>();

		if (permissions != null) {
			authorities.addAll(
					permissions.stream().map(p -> new SimpleGrantedAuthority("ROLE_" + p.getName())).collect(Collectors.toSet()));
		}

		return authorities;
	}

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public Boolean isDeleted() {
        return deleted;
    }

    public enum Permission {

        ROLE_ADMIN_READ("admin:read"),
        ROLE_ADMIN_UPDATE("admin:update"),
        ROLE_ADMIN_CREATE("admin:create"),
        ROLE_ADMIN_DELETE("admin:delete"),

        ROLE_MANAGER_READ("management:read"),
        ROLE_MANAGER_UPDATE("management:update"),
        ROLE_MANAGER_CREATE("management:create"),
        ROLE_MANAGER_DELETE("management:delete"),

        ROLE_SUPPLIER_READ("supplier:read"),
        ROLE_SUPPLIER_UPDATE("supplier:update"),
        ROLE_SUPPLIER_CREATE("supplier:create"),
        ROLE_SUPPLIER_DELETE("supplier:delete"),

        ROLE_OPERATOR_CREATE("operator:create");

        private final String permission;

        Permission(final String permission) {
            this.permission = permission;
        }

        public String getPermission() {
            return permission;
        }
    }


    public enum Role {

        USER(Collections.emptySet()),

        ADMIN(
                Set.of(
                        Permission.ROLE_ADMIN_READ,
                        Permission.ROLE_ADMIN_UPDATE,
                        Permission.ROLE_ADMIN_DELETE,
                        Permission.ROLE_ADMIN_CREATE,
                        Permission.ROLE_MANAGER_READ,
                        Permission.ROLE_MANAGER_UPDATE,
                        Permission.ROLE_MANAGER_DELETE,
                        Permission.ROLE_MANAGER_CREATE
                )
        ),

        SUPERADMIN(
                Set.of(
                        Permission.ROLE_ADMIN_READ,
                        Permission.ROLE_ADMIN_UPDATE,
                        Permission.ROLE_ADMIN_DELETE,
                        Permission.ROLE_ADMIN_CREATE,
                        Permission.ROLE_MANAGER_READ,
                        Permission.ROLE_MANAGER_UPDATE,
                        Permission.ROLE_MANAGER_DELETE,
                        Permission.ROLE_MANAGER_CREATE
                )
        ),

        MANAGER(
                Set.of(
                        Permission.ROLE_MANAGER_READ,
                        Permission.ROLE_MANAGER_UPDATE,
                        Permission.ROLE_MANAGER_DELETE,
                        Permission.ROLE_MANAGER_CREATE
                )
        ),

        SUPPLIER(
                Set.of(
                        Permission.ROLE_SUPPLIER_READ,
                        Permission.ROLE_SUPPLIER_UPDATE,
                        Permission.ROLE_SUPPLIER_DELETE,
                        Permission.ROLE_SUPPLIER_CREATE
                )
        ),

        WAREHOUSE(Collections.emptySet()),

        BUSINESS_CUSTOMER(Collections.emptySet());

        private final Set<Permission> permissions;

        Role(final Set<Permission> permissions) {
            this.permissions = permissions;
        }

        public Set<Permission> getPermissions() {
            return permissions;
        }
    }

    public static UserEntityBuilder builder() {
        return new UserEntityBuilder();
    }

    public UserId getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public String getLanguage() {
        return language;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getEncryptedApiKey() {
        return encryptedApiKey;
    }

    public Instant getApiKeyIssuedAt() {
        return apiKeyIssuedAt;
    }

    public McpKeyId getMcpKeyId() {
        return mcpKeyId;
    }

    public Set<RolePermissionEntity> getPermissions() {
        return permissions;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public Boolean getInitial() {
        return initial;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUserId(final UserId userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setRole(final Role role) {
        this.role = role;
    }

    public void setDepartmentId(final DepartmentId departmentId) {
        this.departmentId = departmentId;
    }

    public void setLanguage(final String language) {
        this.language = language;
    }

    public void setApiKey(final String apiKey) {
        this.apiKey = apiKey;
    }

    public void setEncryptedApiKey(final String encryptedApiKey) {
        this.encryptedApiKey = encryptedApiKey;
    }

    public void setApiKeyIssuedAt(final Instant apiKeyIssuedAt) {
        this.apiKeyIssuedAt = apiKeyIssuedAt;
    }

    public void setMcpKeyId(final McpKeyId mcpKeyId) {
        this.mcpKeyId = mcpKeyId;
    }

    public void setPermissions(final Set<RolePermissionEntity> permissions) {
        this.permissions = permissions;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setInitial(final Boolean initial) {
        this.initial = initial;
    }

    public void setCreatedAt(final Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserEntity other)) {
            return false;
        }
        return Objects.equals(userId, other.userId)
                && Objects.equals(username, other.username)
                && Objects.equals(password, other.password)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(email, other.email)
                && Objects.equals(role, other.role)
                && Objects.equals(departmentId, other.departmentId)
                && Objects.equals(language, other.language)
                && Objects.equals(apiKey, other.apiKey)
                && Objects.equals(encryptedApiKey, other.encryptedApiKey)
                && Objects.equals(apiKeyIssuedAt, other.apiKeyIssuedAt)
                && Objects.equals(mcpKeyId, other.mcpKeyId)
                && Objects.equals(permissions, other.permissions)
                && Objects.equals(deleted, other.deleted)
                && Objects.equals(initial, other.initial)
                && Objects.equals(createdAt, other.createdAt)
                && Objects.equals(updatedAt, other.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, username, password, firstName, lastName, email, role, departmentId, language, apiKey, encryptedApiKey, apiKeyIssuedAt, mcpKeyId, permissions, deleted, initial, createdAt, updatedAt);
    }

    @Override
    public String toString() {
        return "UserEntity(userId=" + userId
                + ", username=" + username
                + ", password=" + password
                + ", firstName=" + firstName
                + ", lastName=" + lastName
                + ", email=" + email
                + ", role=" + role
                + ", departmentId=" + departmentId
                + ", language=" + language
                + ", apiKey=" + apiKey
                + ", apiKeyIssuedAt=" + apiKeyIssuedAt
                + ", mcpKeyId=" + mcpKeyId
                + ", permissions=" + permissions
                + ", deleted=" + deleted
                + ", initial=" + initial
                + ", createdAt=" + createdAt
                + ", updatedAt=" + updatedAt + ")";
    }

    public static class UserEntityBuilder {

        private UserId userId;
        private String username;
        private String password;
        private String firstName;
        private String lastName;
        private String email;
        private Role role;
        private DepartmentId departmentId;
        private String language;
        private String apiKey;
        private String encryptedApiKey;
        private Instant apiKeyIssuedAt;
        private McpKeyId mcpKeyId;
        private Set<RolePermissionEntity> permissions;
        private Boolean deleted;
        private Boolean initial;
        private Instant createdAt;
        private Instant updatedAt;

        UserEntityBuilder() {
        }

        public UserEntityBuilder userId(final UserId userId) {
            this.userId = userId;
            return this;
        }

        public UserEntityBuilder username(final String username) {
            this.username = username;
            return this;
        }

        public UserEntityBuilder password(final String password) {
            this.password = password;
            return this;
        }

        public UserEntityBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public UserEntityBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public UserEntityBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public UserEntityBuilder role(final Role role) {
            this.role = role;
            return this;
        }

        public UserEntityBuilder departmentId(final DepartmentId departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public UserEntityBuilder language(final String language) {
            this.language = language;
            return this;
        }

        public UserEntityBuilder apiKey(final String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public UserEntityBuilder encryptedApiKey(final String encryptedApiKey) {
            this.encryptedApiKey = encryptedApiKey;
            return this;
        }

        public UserEntityBuilder apiKeyIssuedAt(final Instant apiKeyIssuedAt) {
            this.apiKeyIssuedAt = apiKeyIssuedAt;
            return this;
        }

        public UserEntityBuilder mcpKeyId(final McpKeyId mcpKeyId) {
            this.mcpKeyId = mcpKeyId;
            return this;
        }

        public UserEntityBuilder permissions(final Set<RolePermissionEntity> permissions) {
            this.permissions = permissions;
            return this;
        }

        public UserEntityBuilder deleted(final Boolean deleted) {
            this.deleted = deleted;
            return this;
        }

        public UserEntityBuilder initial(final Boolean initial) {
            this.initial = initial;
            return this;
        }

        public UserEntityBuilder createdAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public UserEntityBuilder updatedAt(final Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public UserEntity build() {
            return new UserEntity(userId, username, password, firstName, lastName, email, role, departmentId, language, apiKey, encryptedApiKey, apiKeyIssuedAt, mcpKeyId, permissions, deleted, initial, createdAt, updatedAt);
        }
    }
}
