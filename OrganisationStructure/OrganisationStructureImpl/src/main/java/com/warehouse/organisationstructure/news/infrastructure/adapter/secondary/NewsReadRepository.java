package com.warehouse.organisationstructure.news.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;
import com.warehouse.organisationstructure.news.infrastructure.adapter.secondary.entity.NewsEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("organisationstructure.newsReadRepository")
public interface NewsReadRepository extends JpaRepository<NewsEntity, NewsId> {

    List<NewsEntity> findByStatus(final NewsStatus status, final Pageable pageable);

    long countByStatus(final NewsStatus status);
}
