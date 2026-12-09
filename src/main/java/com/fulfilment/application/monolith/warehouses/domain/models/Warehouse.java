package com.fulfilment.application.monolith.warehouses.domain.models;

import java.time.LocalDateTime;

public class Warehouse {

  private String id;

  // unique identifier
  private String businessUnitCode;

  private String location;

  private Integer capacity;

  private Integer stock;

  private LocalDateTime createdAt;

  private LocalDateTime archivedAt;

  private Warehouse() {}

  public static Builder builder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder()
        .id(id)
        .businessUnitCode(businessUnitCode)
        .location(location)
        .capacity(capacity)
        .stock(stock)
        .createdAt(createdAt)
        .archivedAt(archivedAt);
  }

  public void setId(String id) {
    this.id = id;
  }

  public void setBusinessUnitCode(String businessUnitCode) {
    this.businessUnitCode = businessUnitCode;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public void setCapacity(Integer capacity) {
    this.capacity = capacity;
  }

  public void setStock(Integer stock) {
    this.stock = stock;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public void setArchivedAt(LocalDateTime archivedAt) {
    this.archivedAt = archivedAt;
  }

  public String getId() {
    return id;
  }

  public String getBusinessUnitCode() {
    return businessUnitCode;
  }

  public String getLocation() {
    return location;
  }

  public Integer getCapacity() {
    return capacity;
  }

  public Integer getStock() {
    return stock;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getArchivedAt() {
    return archivedAt;
  }

  public static final class Builder {
    private String id;
    private String businessUnitCode;
    private String location;
    private Integer capacity;
    private Integer stock;
    private LocalDateTime createdAt;
    private LocalDateTime archivedAt;

    private Builder() {}

    public Builder id(String id) {
      this.id = id;
      return this;
    }

    public Builder businessUnitCode(String businessUnitCode) {
      this.businessUnitCode = businessUnitCode;
      return this;
    }

    public Builder location(String location) {
      this.location = location;
      return this;
    }

    public Builder capacity(Integer capacity) {
      this.capacity = capacity;
      return this;
    }

    public Builder stock(Integer stock) {
      this.stock = stock;
      return this;
    }

    public Builder createdAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder archivedAt(LocalDateTime archivedAt) {
      this.archivedAt = archivedAt;
      return this;
    }

    public Warehouse build() {
      Warehouse warehouse = new Warehouse();
      warehouse.id = id;
      warehouse.businessUnitCode = businessUnitCode;
      warehouse.location = location;
      warehouse.capacity = capacity;
      warehouse.stock = stock;
      warehouse.createdAt = createdAt;
      warehouse.archivedAt = archivedAt;
      return warehouse;
    }
  }
}
