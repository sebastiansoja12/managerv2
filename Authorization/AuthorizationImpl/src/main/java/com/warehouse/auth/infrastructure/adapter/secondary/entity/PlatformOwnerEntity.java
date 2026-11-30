package com.warehouse.auth.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.PlatformOwnerId;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "platform_owners")
public class PlatformOwnerEntity {

    @Id
    @Column(name = "platform_owner_id", unique = true, nullable = false)
    @AttributeOverride(name = "value", column = @Column(name = "platform_owner_id"))
    private PlatformOwnerId platformOwnerId;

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

    @Column(name = "deleted", nullable = false)
    private Boolean deleted;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public PlatformOwnerEntity() {
    }

    public PlatformOwnerEntity(final PlatformOwnerId platformOwnerId,
                               final String username,
                               final String password,
                               final String firstName,
                               final String lastName,
                               final String email,
                               final Boolean deleted,
                               final Instant createdAt,
                               final Instant updatedAt) {
        this.platformOwnerId = platformOwnerId;
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.deleted = deleted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static PlatformOwnerEntityBuilder builder() {
        return new PlatformOwnerEntityBuilder();
    }

    public PlatformOwnerId getPlatformOwnerId() {
        return platformOwnerId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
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

    public Boolean getDeleted() {
        return deleted;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setPlatformOwnerId(final PlatformOwnerId platformOwnerId) {
        this.platformOwnerId = platformOwnerId;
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

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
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
        if (!(o instanceof PlatformOwnerEntity other)) {
            return false;
        }
        return Objects.equals(platformOwnerId, other.platformOwnerId)
                && Objects.equals(username, other.username)
                && Objects.equals(password, other.password)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(email, other.email)
                && Objects.equals(deleted, other.deleted)
                && Objects.equals(createdAt, other.createdAt)
                && Objects.equals(updatedAt, other.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(platformOwnerId, username, password, firstName, lastName, email, deleted, createdAt, updatedAt);
    }

    @Override
    public String toString() {
        return "PlatformOwnerEntity(platformOwnerId=" + platformOwnerId
                + ", username=" + username
                + ", password=" + password
                + ", firstName=" + firstName
                + ", lastName=" + lastName
                + ", email=" + email
                + ", deleted=" + deleted
                + ", createdAt=" + createdAt
                + ", updatedAt=" + updatedAt + ")";
    }

    public static class PlatformOwnerEntityBuilder {

        private PlatformOwnerId platformOwnerId;
        private String username;
        private String password;
        private String firstName;
        private String lastName;
        private String email;
        private Boolean deleted;
        private Instant createdAt;
        private Instant updatedAt;

        PlatformOwnerEntityBuilder() {
        }

        public PlatformOwnerEntityBuilder platformOwnerId(final PlatformOwnerId platformOwnerId) {
            this.platformOwnerId = platformOwnerId;
            return this;
        }

        public PlatformOwnerEntityBuilder username(final String username) {
            this.username = username;
            return this;
        }

        public PlatformOwnerEntityBuilder password(final String password) {
            this.password = password;
            return this;
        }

        public PlatformOwnerEntityBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public PlatformOwnerEntityBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public PlatformOwnerEntityBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public PlatformOwnerEntityBuilder deleted(final Boolean deleted) {
            this.deleted = deleted;
            return this;
        }

        public PlatformOwnerEntityBuilder createdAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public PlatformOwnerEntityBuilder updatedAt(final Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public PlatformOwnerEntity build() {
            return new PlatformOwnerEntity(platformOwnerId, username, password, firstName, lastName, email, deleted, createdAt, updatedAt);
        }
    }
}
