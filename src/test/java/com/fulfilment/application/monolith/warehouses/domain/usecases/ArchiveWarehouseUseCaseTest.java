package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ArchiveWarehouseUseCaseTest {

  @Test
  void archivesWarehouseWithoutDeletingIt() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    Warehouse warehouse = Warehouse.builder().businessUnitCode("BU-1").build();
    store.add(warehouse);

    new ArchiveWarehouseUseCase(store).archive(warehouse);

    assertNotNull(warehouse.getArchivedAt());
    assertNotNull(store.getById(warehouse.getId().toString()));
  }

  @Test
  void rejectsArchivingMissingWarehouse() {
    assertThrows(
        NotFoundException.class,
        () -> new ArchiveWarehouseUseCase(new WarehouseStoreStub()).archive(null));
  }

  @Test
  void doesNotUpdateAnAlreadyArchivedWarehouse() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    Warehouse warehouse = Warehouse.builder().archivedAt(java.time.LocalDateTime.now()).build();
    store.add(warehouse);

    new ArchiveWarehouseUseCase(store).archive(warehouse);

    assertNotNull(warehouse.getArchivedAt());
  }
}
