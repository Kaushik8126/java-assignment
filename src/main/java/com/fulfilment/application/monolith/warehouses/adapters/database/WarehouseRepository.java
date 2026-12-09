package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class WarehouseRepository
    implements WarehouseStore, PanacheRepositoryBase<DbWarehouse, String> {

  @Override
  public List<Warehouse> getAll() {
    return this.list("archivedAt is null").stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    if (warehouse.getId() == null || warehouse.getId().isBlank()) {
      warehouse.setId(UUID.randomUUID().toString());
    }
    var entity = new DbWarehouse();
    copyToEntity(warehouse, entity);
    this.persist(entity);
  }

  @Override
  public void update(Warehouse warehouse) {
    if (warehouse.getId() == null) {
      throw new NotFoundException("Warehouse does not have a persisted ID.");
    }
    DbWarehouse entity = this.findById(warehouse.getId());
    if (entity == null) {
      throw new NotFoundException(
          "Warehouse with id of " + warehouse.getId() + " does not exist.");
    }
    copyToEntity(warehouse, entity);
  }

  @Override
  public void remove(Warehouse warehouse) {
    if (warehouse.getId() != null) {
      this.deleteById(warehouse.getId());
    }
  }

  @Override
  public Warehouse getById(String id) {
    DbWarehouse entity = this.findById(id);
    return entity == null ? null : entity.toWarehouse();
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse entity =
        this.find("lower(businessUnitCode) = lower(?1) and archivedAt is null", buCode)
            .firstResult();
    return entity == null ? null : entity.toWarehouse();
  }

  private void copyToEntity(Warehouse warehouse, DbWarehouse entity) {
    entity.id = warehouse.getId();
    entity.businessUnitCode = warehouse.getBusinessUnitCode();
    entity.location = warehouse.getLocation();
    entity.capacity = warehouse.getCapacity();
    entity.stock = warehouse.getStock();
    entity.createdAt = warehouse.getCreatedAt();
    entity.archivedAt = warehouse.getArchivedAt();
  }
}
