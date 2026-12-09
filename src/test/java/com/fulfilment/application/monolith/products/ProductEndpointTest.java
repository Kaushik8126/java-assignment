package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsNot.not;

import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ProductEndpointTest {

  @Test
  public void testCrudProduct() {
    final String path = "product";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(containsString("TONSTAD"), containsString("KALLAX"), containsString("BESTÅ"));

    // Delete the TONSTAD:
    given().when().delete(path + "/1").then().statusCode(204);

    // List all, TONSTAD should be missing now:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(not(containsString("TONSTAD")), containsString("KALLAX"), containsString("BESTÅ"));
  }

  @Test
  public void testProductCreateReadUpdateAndValidation() {
    String name = "P-" + UUID.randomUUID().toString().substring(0, 10);
    String path = "product";

    long id =
        given()
            .contentType("application/json")
            .body("{\"name\":\"" + name + "\",\"description\":\"before\",\"stock\":2}")
            .when()
            .post(path)
            .then()
            .statusCode(201)
            .extract()
            .jsonPath()
            .getLong("id");

    given().when().get(path + "/" + id).then().statusCode(200).body(containsString(name));
    given()
        .contentType("application/json")
        .body(
            "{\"name\":\""
                + name
                + "-UPDATED\",\"description\":\"after\",\"price\":2.50,\"stock\":3}")
        .when()
        .put(path + "/" + id)
        .then()
        .statusCode(200)
        .body(containsString(name + "-UPDATED"));

    given()
        .contentType("application/json")
        .body("{\"id\":999,\"name\":\"BAD\",\"stock\":1}")
        .when()
        .post(path)
        .then()
        .statusCode(422);
    given()
        .contentType("application/json")
        .body("{\"stock\":1}")
        .when()
        .put(path + "/" + id)
        .then()
        .statusCode(422);
    given()
        .contentType("application/json")
        .body("{\"name\":\"missing\"}")
        .when()
        .put(path + "/999999")
        .then()
        .statusCode(404);
    given().when().get(path + "/999999").then().statusCode(404);
    given().when().delete(path + "/999999").then().statusCode(404);
    given().when().delete(path + "/" + id).then().statusCode(204);
  }
}
