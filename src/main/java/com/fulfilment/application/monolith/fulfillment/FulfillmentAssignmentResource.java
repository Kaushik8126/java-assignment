package com.fulfilment.application.monolith.fulfillment;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/store/{storeId}/products/{productId}/warehouses")
@ApplicationScoped
@Produces("application/json")
public class FulfillmentAssignmentResource {

  @Inject FulfillmentAssignmentService fulfillmentAssignmentService;

  @POST
  @Path("/{warehouseId}")
  public Response assign(
      @PathParam("storeId") long storeId,
      @PathParam("productId") long productId,
      @PathParam("warehouseId") String warehouseId) {
    FulfillmentAssignmentResponse assignment =
        fulfillmentAssignmentService.assign(storeId, productId, warehouseId);
    return Response.status(Response.Status.CREATED).entity(assignment).build();
  }

  @GET
  public List<FulfillmentAssignmentResponse> list(
      @PathParam("storeId") long storeId, @PathParam("productId") long productId) {
    return fulfillmentAssignmentService.list(storeId, productId);
  }

  @DELETE
  @Path("/{warehouseId}")
  public Response remove(
      @PathParam("storeId") long storeId,
      @PathParam("productId") long productId,
      @PathParam("warehouseId") String warehouseId) {
    fulfillmentAssignmentService.remove(storeId, productId, warehouseId);
    return Response.noContent().build();
  }
}
