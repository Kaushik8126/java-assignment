package com.warehouse.api;

import com.warehouse.api.beans.Product;
import com.warehouse.api.beans.ProductRequest;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import java.util.List;

/**
 * A JAX-RS interface. An implementation of this interface must be provided.
 */
@Path("/product")
public interface ProductResource {
  @GET
  @Produces("application/json")
  List<Product> listProducts();

  @POST
  @Produces("application/json")
  @Consumes("application/json")
  Product createProduct(@NotNull ProductRequest data);

  @Path("/{id}")
  @GET
  @Produces("application/json")
  Product getProduct(@PathParam("id") long id);

  @Path("/{id}")
  @PUT
  @Produces("application/json")
  @Consumes("application/json")
  Product replaceProduct(@PathParam("id") long id, @NotNull ProductRequest data);

  /**
   * <p>
   * Deletes the product and its fulfilment assignments.
   * </p>
   * 
   */
  @Path("/{id}")
  @DELETE
  void deleteProduct(@PathParam("id") long id);
}
