package com.warehouse.auth.infrastructure.adapter.secondary.mapper;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.vo.OrganizationUserState;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.UserEntity;

public abstract class UserToModelMapper {

    public static OrganizationUser map(final UserEntity entity) {
        return OrganizationUser.rehydrate(new OrganizationUserState(
                entity.getUserId(),
                entity.operatorId(),
                entity.getUsername(),
                entity.getPassword(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                UserRoleMapper.map(entity.getRole()),
                entity.getDepartmentId(),
                entity.getLanguage(),
                entity.getApiKey(),
                entity.getApiKeyIssuedAt(),
                entity.getMcpKeyId(),
                UserPermissionToModelMapper.map(entity.getPermissions()),
                entity.isDeleted(),
                entity.getInitial(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()));
    }
}
