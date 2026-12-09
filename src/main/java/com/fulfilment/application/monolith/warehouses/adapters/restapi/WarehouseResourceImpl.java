package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/warehouse")
@RequestScoped
@Produces("application/json")
@Consumes("application/json")
public class WarehouseResourceImpl implements  WarehouseResource {

  @Inject WarehouseStore warehouseStore;
  @Inject CreateWarehouseOperation createWarehouse;
  @Inject ReplaceWarehouseOperation replaceWarehouse;
  @Inject ArchiveWarehouseOperation archiveWarehouse;

  @GET
  public List<Warehouse> listAllWarehousesUnits() {
    return warehouseStore.getAll().stream().map(this::toWarehouseResponse).toList();
  }

  @POST
  @Transactional
  public Response createANewWarehouseUnit(Warehouse data) {
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse =
        toWarehouse(data);
    createWarehouse.create(warehouse);
    return Response.status(Response.Status.CREATED)
        .entity(toWarehouseResponse(warehouse))
        .build();
  }

  @GET
  @Path("/{id}")
  public Response getAWarehouseUnitByID(@PathParam("id") String id) {
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse =
        warehouseStore.getById(id);
    if (warehouse == null || warehouse.getArchivedAt() != null) {
      throw new NotFoundException("Warehouse with id of " + id + " does not exist.");
    }
    return Response.ok(toWarehouseResponse(warehouse)).build();
  }

  @DELETE
  @Path("/{id}")
  @Transactional
  public Response archiveAWarehouseUnitByID(@PathParam("id") String id) {
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse =
        warehouseStore.getById(id);
    if (warehouse == null || warehouse.getArchivedAt() != null) {
      throw new NotFoundException("Warehouse with id of " + id + " does not exist.");
    }
    archiveWarehouse.archive(warehouse);
    return Response.status(Response.Status.NO_CONTENT).build();
  }

  @POST
  @Path("/{businessUnitCode}/replacement")
  @Transactional
  public Warehouse replaceTheCurrentActiveWarehouse(
      @PathParam("businessUnitCode") String businessUnitCode, Warehouse data) {
    if (data == null) {
      throw new BadRequestException("Replacement warehouse data is required.");
    }
    if (data.getBusinessUnitCode() == null
        || !data.getBusinessUnitCode().equalsIgnoreCase(businessUnitCode)) {
      throw new BadRequestException(
          "Replacement warehouse business unit code must match the path parameter.");
    }
    Warehouse replacement =
        toWarehouse(data);
    replaceWarehouse.replace(replacement);
    return toWarehouseResponse(replacement);
  }

  private Warehouse toWarehouseResponse(
      Warehouse warehouse) {
    return Warehouse.builder()
        .id(warehouse.getId())
        .businessUnitCode(warehouse.getBusinessUnitCode())
        .location(warehouse.getLocation())
        .capacity(warehouse.getCapacity())
        .stock(warehouse.getStock())
        .build();
  }

  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toWarehouse(
      Warehouse request) {
    if (request == null) {
      throw new BadRequestException("Warehouse data is required.");
    }
    return com.fulfilment.application.monolith.warehouses.domain.models.Warehouse.builder()
        .businessUnitCode(request.getBusinessUnitCode())
        .location(request.getLocation())
        .capacity(request.getCapacity())
        .stock(request.getStock())
        .build();
  }
}
