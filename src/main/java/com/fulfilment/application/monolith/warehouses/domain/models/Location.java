package com.fulfilment.application.monolith.warehouses.domain.models;

public class Location {
  private String identification;

  // maximum number of warehouses that can be created in this location
  private int maxNumberOfWarehouses;

  // maximum capacity of the location summing all the warehouse capacities
  private int maxCapacity;

  private Location() {}

  public static Builder builder() {
    return new Builder();
  }

  public String getIdentification() {
    return identification;
  }

  public void setIdentification(String identification) {
    this.identification = identification;
  }

  public int getMaxNumberOfWarehouses() {
    return maxNumberOfWarehouses;
  }

  public void setMaxNumberOfWarehouses(int maxNumberOfWarehouses) {
    this.maxNumberOfWarehouses = maxNumberOfWarehouses;
  }

  public int getMaxCapacity() {
    return maxCapacity;
  }

  public void setMaxCapacity(int maxCapacity) {
    this.maxCapacity = maxCapacity;
  }

  public static final class Builder {
    private String identification;
    private int maxNumberOfWarehouses;
    private int maxCapacity;

    private Builder() {}

    public Builder identification(String identification) {
      this.identification = identification;
      return this;
    }

    public Builder maxNumberOfWarehouses(int maxNumberOfWarehouses) {
      this.maxNumberOfWarehouses = maxNumberOfWarehouses;
      return this;
    }

    public Builder maxCapacity(int maxCapacity) {
      this.maxCapacity = maxCapacity;
      return this;
    }

    public Location build() {
      Location location = new Location();
      location.identification = identification;
      location.maxNumberOfWarehouses = maxNumberOfWarehouses;
      location.maxCapacity = maxCapacity;
      return location;
    }
  }
}
