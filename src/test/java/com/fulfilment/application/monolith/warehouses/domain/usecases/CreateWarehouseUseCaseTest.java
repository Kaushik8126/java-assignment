package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CreateWarehouseUseCaseTest {

  @Test
  void createsWarehouseWhenAllConstraintsAreSatisfied() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    CreateWarehouseUseCase useCase =
        new CreateWarehouseUseCase(store, identifier -> location());
    Warehouse warehouse = warehouse("BU-1", "LOC-1", 50, 20);

    useCase.create(warehouse);

    assertNotNull(UUID.fromString(warehouse.getId()));
    assertNotNull(warehouse.getCreatedAt());
    assertEquals("BU-1", store.findByBusinessUnitCode("BU-1").getBusinessUnitCode());
  }

  @Test
  void rejectsDuplicateBusinessUnitCode() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    store.add(warehouse("BU-1", "LOC-1", 50, 20));
    CreateWarehouseUseCase useCase =
        new CreateWarehouseUseCase(store, identifier -> location());

    WebApplicationException exception =
        assertThrows(
            WebApplicationException.class,
            () -> useCase.create(warehouse("BU-1", "LOC-1", 50, 20)));

    assertEquals(409, exception.getResponse().getStatus());
  }

  @Test
  void rejectsWarehouseWhenLocationWarehouseLimitIsReached() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    store.add(warehouse("BU-1", "LOC-1", 20, 10));
    CreateWarehouseUseCase useCase =
        new CreateWarehouseUseCase(store, identifier -> locationWithLimit(1));

    WebApplicationException exception =
        assertThrows(
            WebApplicationException.class,
            () -> useCase.create(warehouse("BU-2", "LOC-1", 20, 10)));

    assertEquals(409, exception.getResponse().getStatus());
  }

  @Test
  void rejectsCapacityThatWouldExceedLocationMaximum() {
    WarehouseStoreStub store = new WarehouseStoreStub();
    store.add(warehouse("BU-1", "LOC-1", 70, 10));
    CreateWarehouseUseCase useCase =
        new CreateWarehouseUseCase(store, identifier -> location());

    WebApplicationException exception =
        assertThrows(
            WebApplicationException.class,
            () -> useCase.create(warehouse("BU-2", "LOC-1", 40, 10)));

    assertEquals(409, exception.getResponse().getStatus());
  }

  @Test
  void rejectsStockThatExceedsWarehouseCapacity() {
    CreateWarehouseUseCase useCase =
        new CreateWarehouseUseCase(
            new WarehouseStoreStub(), identifier -> location());

    assertThrows(
        BadRequestException.class,
        () -> useCase.create(warehouse("BU-1", "LOC-1", 10, 11)));
  }

  @Test
  void rejectsMissingRequiredFieldsAndOverlargeTotalCapacity() {
    CreateWarehouseUseCase useCase =
        new CreateWarehouseUseCase(
            new WarehouseStoreStub(), identifier -> location());
    assertThrows(BadRequestException.class, () -> useCase.create(null));
    assertThrows(
        BadRequestException.class,
        () -> useCase.create(Warehouse.builder().businessUnitCode(" ").build()));

    WarehouseStoreStub store = new WarehouseStoreStub();
    store.add(warehouse("BU-1", "LOC-1", 80, 5));
    CreateWarehouseUseCase capacityUseCase =
        new CreateWarehouseUseCase(store, identifier -> location());
    WebApplicationException exception =
        assertThrows(
            WebApplicationException.class,
            () -> capacityUseCase.create(warehouse("BU-2", "LOC-1", 30, 5)));
    assertEquals(409, exception.getResponse().getStatus());
  }

  @Test
  void rejectsUnknownResolvedLocationAndIncompleteCapacityFields() {
    CreateWarehouseUseCase unknownLocationUseCase =
        new CreateWarehouseUseCase(new WarehouseStoreStub(), identifier -> null);
    assertThrows(
        BadRequestException.class,
        () -> unknownLocationUseCase.create(warehouse("BU-1", "UNKNOWN", 10, 1)));

    CreateWarehouseUseCase useCase =
        new CreateWarehouseUseCase(
            new WarehouseStoreStub(), identifier -> location());
    assertThrows(
        BadRequestException.class,
        () -> useCase.create(Warehouse.builder().businessUnitCode("BU-1").location("LOC-1").build()));
    assertThrows(
        BadRequestException.class,
        () ->
            useCase.create(
                Warehouse.builder()
                    .businessUnitCode("BU-1")
                    .location("LOC-1")
                    .capacity(10)
                    .build()));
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
    return locationWithLimit(3);
  }

  private Location locationWithLimit(int maxWarehouses) {
    return Location.builder()
        .identification("LOC-1")
        .maxNumberOfWarehouses(maxWarehouses)
        .maxCapacity(100)
        .build();
  }
}
