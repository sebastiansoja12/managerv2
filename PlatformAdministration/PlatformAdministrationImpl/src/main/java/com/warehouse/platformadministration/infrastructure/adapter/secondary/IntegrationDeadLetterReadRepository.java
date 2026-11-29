package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.entity.IntegrationDeadLetterEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IntegrationDeadLetterReadRepository
        extends JpaRepository<IntegrationDeadLetterEntity, IntegrationDeadLetterId> {

    boolean existsByDltTopicAndDltPartitionAndDltOffset(final String dltTopic, final int dltPartition,
                                                        final long dltOffset);

    List<IntegrationDeadLetterEntity> findByStatusOrderByFailedAtDesc(final IntegrationDeadLetterStatus status,
                                                                     final Pageable pageable);
}
