package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class WarehouseStoreStub implements WarehouseStore {

  private final List<Warehouse> warehouses = new ArrayList<>();

  @Override
  public List<Warehouse> getAll() {
    return warehouses.stream().filter(warehouse -> warehouse.getArchivedAt() == null).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    if (warehouse.getId() == null) {
      warehouse.setId(UUID.randomUUID().toString());
    }
    warehouses.add(warehouse);
  }

  @Override
  public void update(Warehouse warehouse) {
    for (int i = 0; i < warehouses.size(); i++) {
      if (warehouses.get(i).getId().equals(warehouse.getId())) {
        warehouses.set(i, warehouse);
        return;
      }
    }
    throw new IllegalStateException("Warehouse does not exist.");
  }

  @Override
  public void remove(Warehouse warehouse) {
    warehouses.remove(warehouse);
  }

  @Override
  public Warehouse getById(String id) {
    return warehouses.stream()
        .filter(warehouse -> warehouse.getId().toString().equals(id))
        .findFirst()
        .orElse(null);
  }

  @Override
  public Warehouse findByBusinessUnitCode(String businessUnitCode) {
    return getAll().stream()
        .filter(
            warehouse ->
                warehouse.getBusinessUnitCode().equalsIgnoreCase(businessUnitCode))
        .findFirst()
        .orElse(null);
  }

  void add(Warehouse warehouse) {
    create(warehouse);
  }

  List<Warehouse> allRecords() {
    return warehouses;
  }
}
