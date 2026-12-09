package com.fulfilment.application.monolith.fulfillment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class FulfillmentAssignmentModelTest {

  @Test
  void supportsDefaultAndAssociatedAssignmentConstruction() {
    assertEquals(null, new FulfillmentAssignment().store);

    Store store = new Store("Store");
    Product product = new Product("Product");
    DbWarehouse warehouse = new DbWarehouse();
    warehouse.id = "warehouse-id";
    FulfillmentAssignment assignment = new FulfillmentAssignment(store, product, warehouse);

    assertEquals(store, assignment.store);
    assertEquals(product, assignment.product);
    assertEquals(warehouse, assignment.warehouse);
    assertEquals(null, new Store().name);
    assertEquals("Named Store", new Store("Named Store").name);
  }
}
