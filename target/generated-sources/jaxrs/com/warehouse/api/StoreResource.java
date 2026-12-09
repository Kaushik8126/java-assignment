package com.warehouse.api;

import com.warehouse.api.beans.FulfillmentAssignment;
import com.warehouse.api.beans.Store;
import com.warehouse.api.beans.StoreRequest;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import java.util.List;

/**
 * A JAX-RS interface. An implementation of this interface must be provided.
 */
@Path("/store")
public interface StoreResource {
  @GET
  @Produces("application/json")
  List<Store> listStores();

  @POST
  @Produces("application/json")
  @Consumes("application/json")
  Store createStore(@NotNull StoreRequest data);

  @Path("/{id}")
  @GET
  @Produces("application/json")
  Store getStore(@PathParam("id") long id);

  @Path("/{id}")
  @PUT
  @Consumes("application/json")
  void replaceStore(@PathParam("id") long id, @NotNull StoreRequest data);

  /**
   * <p>
   * Deletes the store and its fulfilment assignments.
   * </p>
   * 
   */
  @Path("/{id}")
  @DELETE
  void deleteStore(@PathParam("id") long id);

  @Path("/{id}")
  @PATCH
  @Produces("application/json")
  @Consumes("application/json")
  Store patchStore(@PathParam("id") long id, @NotNull StoreRequest data);

  @Path("/{storeId}/products/{productId}/warehouses")
  @GET
  @Produces("application/json")
  List<FulfillmentAssignment> listProductWarehousesForStore(@PathParam("storeId") long storeId,
      @PathParam("productId") long productId);

  /**
   * <p>
   * Each product may use at most two warehouses per store, each store may use at
   * most three different warehouses, and each warehouse may hold at most five
   * different product types. Duplicate assignments are rejected.
   * </p>
   * 
   */
  @Path("/{storeId}/products/{productId}/warehouses/{warehouseId}")
  @POST
  @Produces("application/json")
  FulfillmentAssignment assignWarehouseToProductForStore(@PathParam("storeId") long storeId,
      @PathParam("productId") long productId, @PathParam("warehouseId") String warehouseId);

  @Path("/{storeId}/products/{productId}/warehouses/{warehouseId}")
  @DELETE
  void removeWarehouseAssignment(@PathParam("storeId") long storeId, @PathParam("productId") long productId,
      @PathParam("warehouseId") String warehouseId);
}
