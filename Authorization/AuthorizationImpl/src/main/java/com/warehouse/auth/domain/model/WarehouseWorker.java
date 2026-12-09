package com.warehouse.auth.domain.model;

public class WarehouseWorker extends OrganizationUser {

    @Override
    public Role getRole() {
        return Role.WAREHOUSE;
    }
}
