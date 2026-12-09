package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response;

import java.util.List;

public interface WarehouseResource {
    List<Warehouse> listAllWarehousesUnits();

    Response createANewWarehouseUnit(@NotNull Warehouse data);

    Response getAWarehouseUnitByID(String id);

    Response archiveAWarehouseUnitByID(String id);
}
