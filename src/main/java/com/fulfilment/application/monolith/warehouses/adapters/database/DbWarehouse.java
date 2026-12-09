package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse")
@Cacheable
public class DbWarehouse {

  @Id public String id;

  public String businessUnitCode;

  public String location;

  public Integer capacity;

  public Integer stock;

  public LocalDateTime createdAt;

  public LocalDateTime archivedAt;

  public DbWarehouse() {}

  public Warehouse toWarehouse() {
    return Warehouse.builder()
        .id(this.id)
        .businessUnitCode(this.businessUnitCode)
        .location(this.location)
        .capacity(this.capacity)
        .stock(this.stock)
        .createdAt(this.createdAt)
        .archivedAt(this.archivedAt)
        .build();
  }
}
