package com.warehouse.process.domain.event;

import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public interface ProcessEvent extends DomainEvent {

    ProcessLogSnapshot getSnapshot();
}
