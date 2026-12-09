package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(
      WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    validate(warehouse, null);
    warehouse.setId(null);
    warehouse.setCreatedAt(LocalDateTime.now());
    warehouse.setArchivedAt(null);
    warehouseStore.create(warehouse);
  }

  void validate(Warehouse warehouse, Warehouse warehouseBeingReplaced) {
    if (warehouse == null
        || warehouse.getBusinessUnitCode() == null
        || warehouse.getBusinessUnitCode().isBlank()
        || warehouse.getLocation() == null
        || warehouse.getLocation().isBlank()
        || warehouse.getCapacity() == null
        || warehouse.getStock() == null) {
      throw new BadRequestException(
          "Business unit code, location, capacity, and stock are required.");
    }
    if (warehouse.getCapacity() < 0
        || warehouse.getStock() < 0
        || warehouse.getStock() > warehouse.getCapacity()) {
      throw new BadRequestException(
          "Capacity and stock must be non-negative and stock cannot exceed capacity.");
    }

    var activeWarehouses = warehouseStore.getAll();
    boolean codeAlreadyExists =
        activeWarehouses.stream()
            .anyMatch(
                existing ->
                    warehouse
                            .getBusinessUnitCode()
                            .equalsIgnoreCase(existing.getBusinessUnitCode())
                        && (warehouseBeingReplaced == null
                            || !java.util.Objects.equals(
                                existing.getId(), warehouseBeingReplaced.getId())));
    if (codeAlreadyExists) {
      throw new WebApplicationException(
          "An active warehouse already uses business unit code "
              + warehouse.getBusinessUnitCode()
              + ".",
          Response.Status.CONFLICT);
    }

    var location = locationResolver.resolveByIdentifier(warehouse.getLocation());
    if (location == null) {
      throw new BadRequestException("Unknown warehouse location: " + warehouse.getLocation());
    }
    if (warehouse.getCapacity() > location.getMaxCapacity()) {
      throw new BadRequestException(
          "Warehouse capacity exceeds the maximum capacity for location "
              + location.getIdentification()
              + ".");
    }

    long warehousesAtLocation =
        activeWarehouses.stream()
            .filter(
                existing ->
                    existing.getLocation().equalsIgnoreCase(location.getIdentification()))
            .filter(
                existing ->
                    warehouseBeingReplaced == null
                        || !java.util.Objects.equals(
                            existing.getId(), warehouseBeingReplaced.getId()))
            .count();
    int capacityAtLocation =
        activeWarehouses.stream()
            .filter(
                existing ->
                    existing.getLocation().equalsIgnoreCase(location.getIdentification()))
            .filter(
                existing ->
                    warehouseBeingReplaced == null
                        || !java.util.Objects.equals(
                            existing.getId(), warehouseBeingReplaced.getId()))
            .mapToInt(Warehouse::getCapacity)
            .sum();

    if (warehousesAtLocation + 1 > location.getMaxNumberOfWarehouses()) {
      throw new WebApplicationException(
          "The maximum number of warehouses for location "
              + location.getIdentification()
              + " has been reached.",
          Response.Status.CONFLICT);
    }
    if (capacityAtLocation + warehouse.getCapacity() > location.getMaxCapacity()) {
      throw new WebApplicationException(
          "The maximum total capacity for location "
              + location.getIdentification()
              + " would be exceeded.",
          Response.Status.CONFLICT);
    }
  }
}
