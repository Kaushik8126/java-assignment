package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ReplaceWarehouseUseCaseTest {

  @Test
  void archivesCurrentWarehouseAndCreatesReplacementWithMatchingStock() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    Warehouse current = warehouse("BU-1", "LOC-1", 50, 20);
    current.setCreatedAt(LocalDateTime.now().minusDays(1));
    store.add(current);
    CreateWarehouseUseCase createUseCase =
        new CreateWarehouseUseCase(store, identifier -> location());
    ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store, createUseCase);
    Warehouse replacement = warehouse("BU-1", "LOC-1", 30, 20);

    useCase.replace(replacement);

    assertNotNull(current.getArchivedAt());
    assertNotNull(UUID.fromString(replacement.getId()));
    assertNotNull(replacement.getCreatedAt());
    assertEquals(replacement, store.findByBusinessUnitCode("BU-1"));
    assertEquals(2, store.allRecords().size());
  }

  @Test
  void rejectsReplacementWhenStockDoesNotMatch() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    store.add(warehouse("BU-1", "LOC-1", 50, 20));
    CreateWarehouseUseCase createUseCase =
        new CreateWarehouseUseCase(store, identifier -> location());
    ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store, createUseCase);

    assertThrows(
        BadRequestException.class,
        () -> useCase.replace(warehouse("BU-1", "LOC-1", 50, 19)));
  }

  @Test
  void rejectsReplacementCapacityThatCannotAccommodateCurrentStock() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    store.add(warehouse("BU-1", "LOC-1", 50, 20));
    CreateWarehouseUseCase createUseCase =
        new CreateWarehouseUseCase(store, identifier -> location());
    ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store, createUseCase);

    assertThrows(
        BadRequestException.class,
        () -> useCase.replace(warehouse("BU-1", "LOC-1", 19, 20)));
  }

  @Test
  void rejectsNullOrTooSmallReplacementStockAndUsesCapacityValidation() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    store.add(warehouse("BU-1", "LOC-1", 50, 20));
    CreateWarehouseUseCase createUseCase =
        new CreateWarehouseUseCase(store, identifier -> location());
    ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store, createUseCase);

    assertThrows(
        BadRequestException.class,
        () -> useCase.replace(Warehouse.builder().businessUnitCode("BU-1").build()));
    assertThrows(
        BadRequestException.class,
        () -> useCase.replace(warehouse("BU-1", "LOC-1", 50, 20).toBuilder().stock(19).build()));
    assertThrows(
        BadRequestException.class,
        () -> useCase.replace(warehouse("BU-1", "LOC-1", 50, 20).toBuilder().capacity(10).build()));
  }

  @Test
  void rejectsMissingOrInvalidBusinessUnitCode() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    CreateWarehouseUseCase createUseCase =
        new CreateWarehouseUseCase(store, identifier -> location());
    ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store, createUseCase);

    assertThrows(BadRequestException.class, () -> useCase.replace(null));
    assertThrows(
        BadRequestException.class,
        () -> useCase.replace(Warehouse.builder().businessUnitCode(" ").build()));
    assertThrows(
        NotFoundException.class, () -> useCase.replace(warehouse("UNKNOWN", "LOC-1", 10, 0)));
  }

  private Warehouse warehouse(String code, String location, int capacity, int stock) {
    return Warehouse.builder()
        .businessUnitCode(code)
        .location(location)
        .capacity(capacity)
        .stock(stock)
        .build();
  }

  private Location location() {
    return Location.builder()
        .identification("LOC-1")
        .maxNumberOfWarehouses(2)
        .maxCapacity(100)
        .build();
  }
}
