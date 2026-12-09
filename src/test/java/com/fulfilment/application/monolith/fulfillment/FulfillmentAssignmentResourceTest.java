package com.fulfilment.application.monolith.fulfillment;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasSize;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class FulfillmentAssignmentResourceTest {

  @Inject FulfillmentAssignmentService fulfillmentAssignmentService;

  private final List<String> createdWarehouses = new ArrayList<>();
  private final List<Long> createdProducts = new ArrayList<>();

  @AfterEach
  void cleanUp() {
    for (Long productId : createdProducts) {
      fulfillmentAssignmentService.removeForProduct(productId);
      given().when().delete("/product/" + productId).then().statusCode(204);
    }
    for (String warehouseId : createdWarehouses) {
      given().when().delete("/warehouse/" + warehouseId).then().statusCode(204);
    }
    createdProducts.clear();
    createdWarehouses.clear();
  }

  @Test
  void enforcesFulfillmentWarehouseAndProductLimits() {
    List<String> warehouses = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      warehouses.add(createWarehouse());
    }

    List<Long> products = new ArrayList<>();
    for (int i = 0; i < 6; i++) {
      products.add(createProduct());
    }

    long storeOne = 1;
    assign(storeOne, products.get(0), warehouses.get(0), 201);
    assign(storeOne, products.get(0), warehouses.get(1), 201);
    assign(storeOne, products.get(0), warehouses.get(2), 409);

    given()
        .when()
        .get(path(storeOne, products.get(0)))
        .then()
        .statusCode(200)
        .body(".", hasSize(2));

    assign(storeOne, products.get(1), warehouses.get(0), 201);
    assign(storeOne, products.get(2), warehouses.get(1), 201);
    assign(storeOne, products.get(3), warehouses.get(2), 201);
    assign(storeOne, products.get(4), warehouses.get(3), 409);

    long storeTwo = 2;
    for (int i = 0; i < 5; i++) {
      assign(storeTwo, products.get(i), warehouses.get(3), 201);
    }
    assign(storeTwo, products.get(5), warehouses.get(3), 409);

    given()
        .when()
        .delete(path(storeOne, products.get(0)) + "/" + warehouses.get(0))
        .then()
        .statusCode(204);
    given()
        .when()
        .get(path(storeOne, products.get(0)))
        .then()
        .statusCode(200)
        .body(".", hasSize(1));
  }

  @Test
  void handlesMissingResourcesDuplicateAssignmentsAndRemoval() {
    String warehouseId = createWarehouse();
    long productId = createProduct();

    given()
        .when()
        .post(path(999999, productId) + "/" + warehouseId)
        .then()
        .statusCode(404);
    given()
        .when()
        .post(path(1, 999999) + "/" + warehouseId)
        .then()
        .statusCode(404);
    given()
        .when()
        .post(path(1, productId) + "/missing-warehouse")
        .then()
        .statusCode(404);

    assign(1, productId, warehouseId, 201);
    assign(1, productId, warehouseId, 409);
    given()
        .when()
        .get(path(1, productId))
        .then()
        .statusCode(200)
        .body(".", hasSize(1));
    given().when().get(path(999999, productId)).then().statusCode(404);
    given().when().get(path(1, 999999)).then().statusCode(404);

    given()
        .when()
        .delete(path(1, productId) + "/" + warehouseId)
        .then()
        .statusCode(204);
    given()
        .when()
        .delete(path(1, productId) + "/" + warehouseId)
        .then()
        .statusCode(404);
    fulfillmentAssignmentService.removeForStore(1);
    fulfillmentAssignmentService.removeForProduct(productId);
  }

  private void assign(long storeId, long productId, String warehouseId, int expectedStatus) {
    given()
        .when()
        .post(path(storeId, productId) + "/" + warehouseId)
        .then()
        .statusCode(expectedStatus);
  }

  private long createProduct() {
    long id =
        given()
        .contentType("application/json")
        .body("{\"name\":\"F-" + UUID.randomUUID().toString().substring(0, 12) + "\",\"stock\":1}")
        .when()
        .post("/product")
        .then()
        .statusCode(201)
        .extract()
        .jsonPath()
        .getLong("id");
    createdProducts.add(id);
    return id;
  }

  private String createWarehouse() {
    String id =
        given()
        .contentType("application/json")
        .body(
            "{\"businessUnitCode\":\"FULFILLMENT-"
                + UUID.randomUUID()
                + "\",\"location\":\"AMSTERDAM-001\",\"capacity\":5,\"stock\":1}")
        .when()
        .post("/warehouse")
        .then()
        .statusCode(201)
        .extract()
        .jsonPath()
        .getString("id");
    createdWarehouses.add(id);
    return id;
  }

  private String path(long storeId, long productId) {
    return "/store/" + storeId + "/products/" + productId + "/warehouses";
  }
}
