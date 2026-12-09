package com.warehouse.api;

import com.warehouse.api.beans.Warehouse;
import com.warehouse.api.beans.WarehouseRequest;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import java.util.List;

/**
 * A JAX-RS interface. An implementation of this interface must be provided.
 */
@Path("/warehouse")
public interface WarehouseResource {
  @GET
  @Produces("application/json")
  List<Warehouse> listWarehouses();

  /**
   * <p>
   * Creates a warehouse with a generated UUID. The business unit code must be
   * unique among active warehouses; the location must exist and have room for the
   * warehouse count and capacity.
   * </p>
   * 
   */
  @POST
  @Produces("application/json")
  @Consumes("application/json")
  Warehouse createWarehouse(@NotNull WarehouseRequest data);

  @Path("/{id}")
  @GET
  @Produces("application/json")
  Warehouse getWarehouse(@PathParam("id") String id);

  /**
   * <p>
   * Archives the active warehouse; archived warehouses are no longer returned by
   * the ID endpoint.
   * </p>
   * 
   */
  @Path("/{id}")
  @DELETE
  void archiveWarehouse(@PathParam("id") String id);

  /**
   * <p>
   * Archives the active warehouse identified by the business unit code and
   * creates its replacement. The body businessUnitCode must match the path
   * parameter. The new warehouse capacity must accommodate the previous warehouse
   * stock, and its stock must match the previous warehouse stock.
   * </p>
   * 
   */
  @Path("/{businessUnitCode}/replacement")
  @POST
  @Produces("application/json")
  @Consumes("application/json")
  Warehouse replaceWarehouse(@PathParam("businessUnitCode") String businessUnitCode, @NotNull WarehouseRequest data);
}
