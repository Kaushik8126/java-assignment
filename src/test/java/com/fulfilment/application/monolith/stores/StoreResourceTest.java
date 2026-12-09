package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class StoreResourceTest {

  @Test
  void performsStoreCrudAndReportsMissingStores() {
    String name = "TEST-" + UUID.randomUUID().toString().substring(0, 8);
    String path = "/store";
    String body = "{\"name\":\"" + name + "\",\"quantityProductsInStock\":4}";

    given()
        .contentType("application/json")
        .body(body)
        .when()
        .post(path)
        .then()
        .statusCode(201)
        .body(containsString(name));

    long id =
        given()
            .when()
            .get(path)
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getLong("find { it.name == '" + name + "' }.id");

    given().when().get(path + "/" + id).then().statusCode(200).body(containsString(name));
    given()
        .contentType("application/json")
        .body("{\"name\":\"" + name + "-UPDATED\",\"quantityProductsInStock\":8}")
        .when()
        .put(path + "/" + id)
        .then()
        .statusCode(204);
    given()
        .contentType("application/json")
        .body("{\"name\":\"" + name + "-PATCHED\",\"quantityProductsInStock\":9}")
        .when()
        .patch(path + "/" + id)
        .then()
        .statusCode(200)
        .body(containsString(name + "-PATCHED"));
    given().when().delete(path + "/" + id).then().statusCode(204);

    given().when().get(path + "/" + id).then().statusCode(404);
    given()
        .contentType("application/json")
        .body("{\"name\":\"missing\",\"quantityProductsInStock\":1}")
        .when()
        .put(path + "/999999")
        .then()
        .statusCode(404);
    given().when().delete(path + "/999999").then().statusCode(404);
  }

  @Test
  void rejectsInvalidStoreRequests() {
    given()
        .contentType("application/json")
        .body("{\"id\":991,\"name\":\"INVALID\",\"quantityProductsInStock\":1}")
        .when()
        .post("/store")
        .then()
        .statusCode(422);

    given()
        .contentType("application/json")
        .body("{\"quantityProductsInStock\":1}")
        .when()
        .put("/store/1")
        .then()
        .statusCode(422);

    given()
        .contentType("application/json")
        .body("{\"quantityProductsInStock\":1}")
        .when()
        .patch("/store/1")
        .then()
        .statusCode(422);

    given()
        .contentType("application/json")
        .body("{\"name\":\"missing\",\"quantityProductsInStock\":1}")
        .when()
        .patch("/store/999999")
        .then()
        .statusCode(404);
  }
}