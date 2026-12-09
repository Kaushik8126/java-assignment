package com.fulfilment.application.monolith.warehouses.adapters.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class WarehouseRepositoryTest {

  @Inject WarehouseRepository repository;

  @Test
  @TestTransaction
  void persistsFindsUpdatesAndRemovesWarehouseByUuid() {
    String id = UUID.randomUUID().toString();
    Warehouse warehouse = warehouse(id, "REPOSITORY-TEST");
    repository.create(warehouse);

    Warehouse created = repository.getById(id);
    assertNotNull(created);
    assertEquals("REPOSITORY-TEST", created.getBusinessUnitCode());
    assertEquals(id, created.getId());

    created.setArchivedAt(java.time.LocalDateTime.now());
    repository.update(created);
    assertNotNull(repository.getById(id).getArchivedAt());

    repository.remove(created);
    assertNull(repository.getById(id));
  }

  @Test
  @TestTransaction
  void generatesUuidWhenPersistingWarehouseWithoutId() {
    Warehouse warehouse = warehouse(null, "REPOSITORY-GENERATED");

    repository.create(warehouse);

    assertNotNull(UUID.fromString(warehouse.getId()));
    assertEquals(warehouse.getId(), repository.getById(warehouse.getId()).getId());
  }

  @Test
  @TestTransaction
  void reportsMissingWarehouseUpdatesAndHandlesNullRemoval() {
    assertNull(repository.getById(UUID.randomUUID().toString()));
    assertNull(repository.findByBusinessUnitCode("MISSING-BU"));
    assertThrows(NotFoundException.class, () -> repository.update(warehouse(null, "NO-ID")));

    Warehouse missing = warehouse(UUID.randomUUID().toString(), "MISSING");
    assertThrows(NotFoundException.class, () -> repository.update(missing));
    repository.remove(warehouse(null, "REMOVE-NO-ID"));
  }

  private Warehouse warehouse(String id, String businessUnitCode) {
    return Warehouse.builder()
        .id(id)
        .businessUnitCode(businessUnitCode)
        .location("AMSTERDAM-001")
        .capacity(10)
        .stock(1)
        .build();
  }
}
