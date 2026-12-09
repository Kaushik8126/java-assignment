package com.fulfilment.application.monolith.warehouses.domain.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.quarkus.test.junit.QuarkusTest;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

@QuarkusTest
class WarehouseModelTest {

  @Test
  void builderCopyAndSettersExposeAllWarehouseProperties() {
    LocalDateTime created = LocalDateTime.now().minusDays(1);
    LocalDateTime archived = LocalDateTime.now();
    Warehouse warehouse =
        Warehouse.builder()
            .id("uuid")
            .businessUnitCode("BU")
            .location("LOC")
            .capacity(20)
            .stock(7)
            .createdAt(created)
            .archivedAt(archived)
            .build();

    Warehouse copy = warehouse.toBuilder().businessUnitCode("BU2").build();
    assertEquals("uuid", copy.getId());
    assertEquals("BU2", copy.getBusinessUnitCode());
    assertEquals("LOC", copy.getLocation());
    assertEquals(20, copy.getCapacity());
    assertEquals(7, copy.getStock());
    assertEquals(created, copy.getCreatedAt());
    assertEquals(archived, copy.getArchivedAt());

    copy.setId("another");
    copy.setBusinessUnitCode("BU3");
    copy.setLocation("LOC2");
    copy.setCapacity(30);
    copy.setStock(8);
    copy.setCreatedAt(null);
    copy.setArchivedAt(null);
    assertEquals("another", copy.getId());
    assertEquals("BU3", copy.getBusinessUnitCode());
    assertEquals("LOC2", copy.getLocation());
    assertEquals(30, copy.getCapacity());
    assertEquals(8, copy.getStock());
    assertNull(copy.getCreatedAt());
    assertNull(copy.getArchivedAt());
  }

  @Test
  void locationBuilderAndAccessorsExposeLocationLimits() {
    Location location =
        Location.builder()
            .identification("LOC")
            .maxNumberOfWarehouses(3)
            .maxCapacity(100)
            .build();
    assertEquals("LOC", location.getIdentification());
    assertEquals(3, location.getMaxNumberOfWarehouses());
    assertEquals(100, location.getMaxCapacity());

    location.setIdentification("LOC2");
    location.setMaxNumberOfWarehouses(4);
    location.setMaxCapacity(150);
    assertEquals("LOC2", location.getIdentification());
    assertEquals(4, location.getMaxNumberOfWarehouses());
    assertEquals(150, location.getMaxCapacity());
  }
}
