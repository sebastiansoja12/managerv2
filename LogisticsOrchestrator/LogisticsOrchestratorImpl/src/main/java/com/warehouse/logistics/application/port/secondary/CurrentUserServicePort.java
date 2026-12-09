package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.enumeration.TerminalUserRole;

public interface CurrentUserServicePort {

    TerminalUserRole currentTerminalUserRole();
}
