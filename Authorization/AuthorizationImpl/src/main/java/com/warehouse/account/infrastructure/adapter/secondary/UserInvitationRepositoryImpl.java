package com.warehouse.account.infrastructure.adapter.secondary;

import com.warehouse.account.application.port.secondary.UserInvitationRepository;
import com.warehouse.account.domain.model.UserInvitation;
import com.warehouse.account.domain.vo.UserInvitationId;
import com.warehouse.account.infrastructure.adapter.secondary.entity.UserInvitationEntity;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.repository.NoTenantContextRepository;
import com.warehouse.commonassets.repository.TenantFilteredRepository;

import java.util.Optional;

public class UserInvitationRepositoryImpl implements UserInvitationRepository {

    private final TenantFilteredRepository<UserInvitationEntity> repository;
    private final NoTenantContextRepository<UserInvitationEntity> noTenantContextRepository;

    public UserInvitationRepositoryImpl(
            final TenantFilteredRepository<UserInvitationEntity> repository,
            final NoTenantContextRepository<UserInvitationEntity> noTenantContextRepository) {
        this.repository = repository;
        this.noTenantContextRepository = noTenantContextRepository;
    }

    @Override
    public Optional<UserInvitation> findBySupplierId(final SupplierId supplierId) {
        return this.noTenantContextRepository.createCriteria(UserInvitationEntity.class)
                .eq("supplierId.value", supplierId.value())
                .one()
                .map(this::toModel);
    }

    @Override
    public Optional<UserInvitation> findByTokenHash(final String tokenHash) {
        return this.noTenantContextRepository.createCriteria(UserInvitationEntity.class)
                .eq("tokenHash", tokenHash)
                .one()
                .map(this::toModel);
    }

    @Override
    public void save(final UserInvitation invitation) {
        final UserInvitationEntity entity = toEntity(invitation);
        if (invitation.getTenantId() == null) {
            this.repository.create(entity);
        } else {
            entity.assignTenant(invitation.getTenantId());
            this.repository.update(entity);
        }
    }

    private UserInvitationEntity toEntity(final UserInvitation invitation) {
        return new UserInvitationEntity(
                invitation.getInvitationId().value(),
                invitation.getUserId(),
                invitation.getSupplierId(),
                invitation.getUsername(),
                invitation.getTokenHash(),
                invitation.getCreatedAt(),
                invitation.getExpiresAt(),
                invitation.getAcceptedAt());
    }

    private UserInvitation toModel(final UserInvitationEntity entity) {
        return new UserInvitation(
                new UserInvitationId(entity.getInvitationId()),
                entity.getUserId(),
                entity.getSupplierId(),
                entity.getUsername(),
                entity.getTokenHash(),
                entity.getCreatedAt(),
                entity.getExpiresAt(),
                entity.getAcceptedAt(),
                entity.tenantId());
    }
}
