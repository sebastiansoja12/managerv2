package com.warehouse.commonassets.repository;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;

class CriteriaTest {

    @Test
    @SuppressWarnings("unchecked")
    void shouldKeepEveryOrderingInCallOrder() {
        final EntityManager entityManager = mock(EntityManager.class);
        final CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        final CriteriaQuery<Object> criteriaQuery = mock(CriteriaQuery.class);
        final Root<Object> root = mock(Root.class);
        final Path<Object> eventTimePath = mock(Path.class);
        final Path<Object> idPath = mock(Path.class);
        final Order eventTimeOrder = mock(Order.class);
        final Order idOrder = mock(Order.class);
        when(entityManager.getCriteriaBuilder()).thenReturn(criteriaBuilder);
        when(criteriaBuilder.createQuery(Object.class)).thenReturn(criteriaQuery);
        when(criteriaQuery.from(Object.class)).thenReturn(root);
        when(root.get("eventTime")).thenReturn(eventTimePath);
        when(root.get("id")).thenReturn(idPath);
        when(criteriaBuilder.asc(eventTimePath)).thenReturn(eventTimeOrder);
        when(criteriaBuilder.desc(idPath)).thenReturn(idOrder);

        new Criteria<>(entityManager, Object.class).asc("eventTime").desc("id");

        verify(criteriaQuery).orderBy(List.of(eventTimeOrder, idOrder));
    }

    @Test
    void shouldLockSelectedRowsForUpdateAndWaitForOtherTransactions() {
        final EntityManager entityManager = mock(EntityManager.class);
        final CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        final CriteriaQuery<Object> criteriaQuery = mock(CriteriaQuery.class);
        final TypedQuery<Object> typedQuery = mock(TypedQuery.class);
        when(entityManager.getCriteriaBuilder()).thenReturn(criteriaBuilder);
        when(criteriaBuilder.createQuery(Object.class)).thenReturn(criteriaQuery);
        when(entityManager.createQuery(criteriaQuery)).thenReturn(typedQuery);

        new Criteria<>(entityManager, Object.class).lockForUpdate().list();

        verify(typedQuery).setLockMode(LockModeType.PESSIMISTIC_WRITE);
        verify(typedQuery, never()).setHint(anyString(), any());
    }
}
