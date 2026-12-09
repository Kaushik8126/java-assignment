package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.warehouse.api.beans.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class WarehouseApiBeanTest {

  @Test
  void readsAndWritesAllWarehouseFields() {
    Warehouse warehouse = new Warehouse();
    UUID id = UUID.fromString("456e8400-e29b-41d4-a716-446655440000");
    warehouse.setId(id);
    warehouse.setBusinessUnitCode("BU");
    warehouse.setLocation("LOC");
    warehouse.setCapacity(20);
    warehouse.setStock(5);

    assertEquals(id, warehouse.getId());
    assertEquals("BU", warehouse.getBusinessUnitCode());
    assertEquals("LOC", warehouse.getLocation());
    assertEquals(20, warehouse.getCapacity());
    assertEquals(5, warehouse.getStock());
  }
}
