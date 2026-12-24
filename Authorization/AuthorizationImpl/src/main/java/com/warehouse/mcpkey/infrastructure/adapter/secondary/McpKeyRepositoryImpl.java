package com.warehouse.mcpkey.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.McpKeyId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.NoTenantContextRepository;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.mcpkey.application.port.secondary.McpKeyRepository;
import com.warehouse.mcpkey.domain.model.McpKey;
import com.warehouse.mcpkey.domain.vo.McpKeySecret;
import com.warehouse.commonassets.security.CredentialCipher;
import com.warehouse.mcpkey.infrastructure.adapter.secondary.entity.McpKeyEntity;

import java.util.List;
import java.util.Optional;

public class McpKeyRepositoryImpl implements McpKeyRepository {

    private final TenantFilteredRepository<McpKeyEntity> repository;
    private final CredentialCipher credentialCipher;
    private final NoTenantContextRepository<McpKeyEntity> noTenantContextRepository;

    public McpKeyRepositoryImpl(final TenantFilteredRepository<McpKeyEntity> repository,
                                final NoTenantContextRepository<McpKeyEntity> noTenantContextRepository,
                                final CredentialCipher credentialCipher) {
        this.repository = repository;
        this.credentialCipher = credentialCipher;
        this.noTenantContextRepository = noTenantContextRepository;
    }

    @Override
    public void save(final McpKey mcpKey) {
        if (mcpKey.getTenantId() == null) {
            this.repository.create(toEntity(mcpKey));
        } else {
            final McpKeyEntity entity = this.noTenantContextRepository.createCriteria(McpKeyEntity.class)
                    .eq("mcpKeyId.value", mcpKey.getMcpKeyId().value())
                    .eq("tenantId.value", mcpKey.getTenantId().value())
                    .one().orElseThrow(() -> new IllegalStateException("Stored MCP key was not found"));
            entity.updateState(mcpKey.getStatus(), mcpKey.getLastUsedAt(), mcpKey.getRevokedAt());
            this.repository.update(entity);
        }
    }

    @Override
    public void saveSecret(final McpKeyId mcpKeyId, final McpKeySecret secret) {
        final McpKeyEntity entity = findEntityById(mcpKeyId)
                .orElseThrow(() -> new IllegalStateException("Stored MCP key was not found"));
        entity.setEncryptedSecret(this.credentialCipher.encrypt(secret.value()));
        this.repository.update(entity);
    }

    @Override
    public Optional<McpKeySecret> findSecretById(final McpKeyId mcpKeyId) {
        return findEntityById(mcpKeyId).map(McpKeyEntity::getEncryptedSecret)
                .map(this.credentialCipher::decrypt).map(McpKeySecret::new);
    }

    private Optional<McpKeyEntity> findEntityById(final McpKeyId mcpKeyId) {
        return this.repository.createCriteria(McpKeyEntity.class)
                .eq("mcpKeyId.value", mcpKeyId.value()).one();
    }

    @Override
    public Optional<McpKey> findById(final McpKeyId mcpKeyId) {
        return findEntityById(mcpKeyId).map(this::toModel);
    }

    @Override
    public List<McpKey> findByOwnerId(final UserId ownerId) {
        return this.repository.createCriteria(McpKeyEntity.class)
                .eq("ownerId.value", ownerId.value())
                .desc("createdAt")
                .list()
                .stream()
                .map(this::toModel)
                .toList();
    }

    @Override
    public Optional<McpKey> findByKeyHash(final String keyHash) {
        return this.noTenantContextRepository.createCriteria(McpKeyEntity.class)
                .eq("keyHash", keyHash)
                .one()
                .map(this::toModel);
    }

    private McpKeyEntity toEntity(final McpKey mcpKey) {
        return new McpKeyEntity(
                mcpKey.getMcpKeyId(),
                mcpKey.getOwnerId(),
                mcpKey.getName(),
                mcpKey.getKeyHash(),
                mcpKey.getKeyPrefix(),
                mcpKey.getStatus(),
                mcpKey.getCreatedAt(),
                mcpKey.getExpiresAt(),
                mcpKey.getLastUsedAt(),
                mcpKey.getRevokedAt());
    }

    private McpKey toModel(final McpKeyEntity entity) {
        return new McpKey(
                entity.getMcpKeyId(),
                entity.getOwnerId(),
                entity.getName(),
                entity.getKeyHash(),
                entity.getKeyPrefix(),
                entity.getCreatedAt(),
                entity.getExpiresAt(),
                entity.getLastUsedAt(),
                entity.getRevokedAt(),
                entity.getStatus(),
                entity.tenantId());
    }
}
