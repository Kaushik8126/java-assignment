package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import java.util.UUID;

@QuarkusTest
class WarehouseResourceTest {

  @Inject WarehouseResourceImpl warehouseResource;

  @Test
  void rejectsNullCreateAndReplacementPayloads() {
    assertThrows(BadRequestException.class, () -> warehouseResource.createANewWarehouseUnit(null));
    assertThrows(
        BadRequestException.class,
        () -> warehouseResource.replaceTheCurrentActiveWarehouse("BU", null));
    assertThrows(
        BadRequestException.class,
        () ->
            warehouseResource.replaceTheCurrentActiveWarehouse(
                "BU", Warehouse.builder().businessUnitCode("OTHER").build()));
  }

  @Test
  void supportsWarehouseLifecycleAndValidatesRequests() {
    String path = "warehouse";
    String businessUnitCode = "WH.TEST.LIFECYCLE";
    String warehouseJson =
        """
        {"businessUnitCode":"WH.TEST.LIFECYCLE","location":"AMSTERDAM-001","capacity":20,"stock":5}
        """;

    Response created =
        given()
            .contentType("application/json")
            .body(warehouseJson)
            .when()
            .post(path)
            .then()
            .statusCode(201)
            .extract()
            .response();
    String originalId = created.jsonPath().getString("id");
    UUID.fromString(originalId);

    given().when().get(path + "/" + originalId).then().statusCode(200);
    given()
        .contentType("application/json")
        .body(warehouseJson)
        .when()
        .post(path)
        .then()
        .statusCode(409);
    given()
        .contentType("application/json")
        .body(
            """
            {"businessUnitCode":"WH.TEST.BAD-LOCATION","location":"NOWHERE-001","capacity":10,"stock":1}
            """)
        .when()
        .post(path)
        .then()
        .statusCode(400);
    given()
        .contentType("application/json")
        .body(
            """
            {"businessUnitCode":"WH.TEST.TOO-LARGE","location":"AMSTERDAM-001","capacity":101,"stock":1}
            """)
        .when()
        .post(path)
        .then()
        .statusCode(400);

    given()
        .contentType("application/json")
        .body(
            """
            {"businessUnitCode":"WH.TEST.LIFECYCLE","location":"AMSTERDAM-001","capacity":30,"stock":4}
            """)
        .when()
        .post(path + "/" + businessUnitCode + "/replacement")
        .then()
        .statusCode(400);
    given()
        .contentType("application/json")
        .body(
            """
            {"businessUnitCode":"WH.TEST.OTHER","location":"AMSTERDAM-001","capacity":30,"stock":5}
            """)
        .when()
        .post(path + "/" + businessUnitCode + "/replacement")
        .then()
        .statusCode(400);
    given()
        .contentType("application/json")
        .body(
            """
            {"businessUnitCode":"WH.TEST.MISSING","location":"AMSTERDAM-001","capacity":30,"stock":5}
            """)
        .when()
        .post(path + "/WH.TEST.MISSING/replacement")
        .then()
        .statusCode(404);

    Response replacement =
        given()
            .contentType("application/json")
            .body(
                """
                {"businessUnitCode":"WH.TEST.LIFECYCLE","location":"AMSTERDAM-001","capacity":30,"stock":5}
                """)
            .when()
            .post(path + "/" + businessUnitCode + "/replacement")
            .then()
            .statusCode(200)
            .extract()
            .response();
    String replacementId = replacement.jsonPath().getString("id");
    UUID.fromString(replacementId);

    given().when().get(path + "/" + originalId).then().statusCode(404);
    given().when().delete(path + "/" + replacementId).then().statusCode(204);
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(not(containsString(businessUnitCode)));
    given().when().get(path + "/" + replacementId).then().statusCode(404);
  }
}
