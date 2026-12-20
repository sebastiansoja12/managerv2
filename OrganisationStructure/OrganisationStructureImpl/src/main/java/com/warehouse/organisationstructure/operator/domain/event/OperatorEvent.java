package com.warehouse.organisationstructure.operator.domain.event;

import com.warehouse.eventoutbox.domain.model.DomainEvent;

import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;

import java.time.Instant;

public interface OperatorEvent extends DomainEvent {

    OperatorSnapshot getSnapshot();

    Instant getTimestamp();
}
