package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.platformadministration.application.port.primary.command.ChangeSystemVariableCommand;
import com.warehouse.platformadministration.domain.vo.SystemVariableView;

import java.util.List;

public interface SystemVariablePort {

    List<SystemVariableView> list();

    SystemVariableView change(final ChangeSystemVariableCommand command);

    /** Publishes every stored value again, so services catch up even if the Kafka topic was lost. */
    void republishStored();
}
