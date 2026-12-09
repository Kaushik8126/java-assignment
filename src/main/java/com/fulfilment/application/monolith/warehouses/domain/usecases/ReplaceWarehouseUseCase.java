package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final CreateWarehouseUseCase createWarehouseUseCase;

  public ReplaceWarehouseUseCase(
      WarehouseStore warehouseStore, CreateWarehouseUseCase createWarehouseUseCase) {
    this.warehouseStore = warehouseStore;
    this.createWarehouseUseCase = createWarehouseUseCase;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    if (newWarehouse == null
        || newWarehouse.getBusinessUnitCode() == null
        || newWarehouse.getBusinessUnitCode().isBlank()) {
      throw new BadRequestException("Business unit code is required for replacement.");
    }
    Warehouse currentWarehouse =
        warehouseStore.findByBusinessUnitCode(newWarehouse.getBusinessUnitCode());
    if (currentWarehouse == null) {
      throw new NotFoundException(
          "Active warehouse with business unit code "
              + newWarehouse.getBusinessUnitCode()
              + " does not exist.");
    }
    if (newWarehouse.getStock() == null
        || !newWarehouse.getStock().equals(currentWarehouse.getStock())) {
      throw new BadRequestException(
          "Replacement warehouse stock must match the current warehouse stock.");
    }
    if (newWarehouse.getCapacity() == null
        || newWarehouse.getCapacity() < currentWarehouse.getStock()) {
      throw new BadRequestException(
          "Replacement warehouse capacity must accommodate the current warehouse stock.");
    }

    createWarehouseUseCase.validate(newWarehouse, currentWarehouse);
    currentWarehouse.setArchivedAt(LocalDateTime.now());
    warehouseStore.update(currentWarehouse);

    newWarehouse.setId(null);
    newWarehouse.setCreatedAt(LocalDateTime.now());
    newWarehouse.setArchivedAt(null);
    warehouseStore.create(newWarehouse);
  }
}
