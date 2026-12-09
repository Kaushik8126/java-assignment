package com.fulfilment.application.monolith.products;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ProductResourceErrorMapperTest {

  @Test
  void mapsHttpAndUnexpectedErrorsToJsonResponses() {
    ProductResource.ErrorMapper mapper = new ProductResource.ErrorMapper();
    mapper.objectMapper = new ObjectMapper();

    Response httpError =
        mapper.toResponse(new WebApplicationException("not found", Response.Status.NOT_FOUND));
    assertEquals(404, httpError.getStatus());

    Response internalError = mapper.toResponse(new IllegalStateException("unexpected"));
    assertEquals(500, internalError.getStatus());
  }

  @Test
  void productConstructorsInitializeNameAsExpected() {
    Product emptyProduct = new Product();
    Product namedProduct = new Product("test-product");

    assertEquals(null, emptyProduct.name);
    assertEquals("test-product", namedProduct.name);
  }
}
