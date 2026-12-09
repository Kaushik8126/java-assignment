package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

@ApplicationScoped
public class FulfillmentAssignmentService {

  @PersistenceContext EntityManager entityManager;

  @Transactional
  public FulfillmentAssignmentResponse assign(long storeId, long productId, String warehouseId) {
    Store store = entityManager.find(Store.class, storeId, LockModeType.PESSIMISTIC_WRITE);
    if (store == null) {
      throw new NotFoundException("Store with id of " + storeId + " does not exist.");
    }

    Product product = entityManager.find(Product.class, productId);
    if (product == null) {
      throw new NotFoundException("Product with id of " + productId + " does not exist.");
    }

    DbWarehouse warehouse =
        entityManager.find(DbWarehouse.class, warehouseId, LockModeType.PESSIMISTIC_WRITE);
    if (warehouse == null || warehouse.archivedAt != null) {
      throw new NotFoundException(
          "Active warehouse with id of " + warehouseId + " does not exist.");
    }

    FulfillmentAssignment existing =
        entityManager
            .createQuery(
                "select assignment from FulfillmentAssignment assignment "
                    + "where assignment.store = :store and assignment.product = :product "
                    + "and assignment.warehouse = :warehouse",
                FulfillmentAssignment.class)
            .setParameter("store", store)
            .setParameter("product", product)
            .setParameter("warehouse", warehouse)
            .getResultList()
            .stream()
            .findFirst()
            .orElse(null);
    if (existing != null) {
      throw conflict("This product is already assigned to this warehouse for the store.");
    }

    long productWarehouseCount =
        count(
            "select count(distinct assignment.warehouse.id) from FulfillmentAssignment assignment "
                + "where assignment.store.id = :storeId and assignment.product.id = :productId "
                + "and assignment.warehouse.archivedAt is null",
            storeId,
            productId);
    if (productWarehouseCount >= 2) {
      throw conflict("A product can be fulfilled by at most 2 warehouses per store.");
    }

    long storeWarehouseCount =
        count(
            "select count(distinct assignment.warehouse.id) from FulfillmentAssignment assignment "
                + "where assignment.store.id = :storeId and assignment.warehouse.archivedAt is null",
            storeId,
            null);
    if (storeWarehouseCount >= 3
        && !isAlreadyFulfilledByStore(storeId, warehouseId)) {
      throw conflict("A store can be fulfilled by at most 3 different warehouses.");
    }

    long warehouseProductCount =
        count(
            "select count(distinct assignment.product.id) from FulfillmentAssignment assignment "
                + "where assignment.warehouse.id = :warehouseId "
                + "and assignment.warehouse.archivedAt is null",
            null,
            null,
            warehouseId);
    if (warehouseProductCount >= 5
        && !isAlreadyFulfilledByWarehouse(warehouseId, productId)) {
      throw conflict("A warehouse can store at most 5 different product types.");
    }

    FulfillmentAssignment assignment = new FulfillmentAssignment(store, product, warehouse);
    entityManager.persist(assignment);
    return toResponse(assignment);
  }

  @Transactional
  public List<FulfillmentAssignmentResponse> list(long storeId, long productId) {
    if (entityManager.find(Store.class, storeId) == null) {
      throw new NotFoundException("Store with id of " + storeId + " does not exist.");
    }
    if (entityManager.find(Product.class, productId) == null) {
      throw new NotFoundException("Product with id of " + productId + " does not exist.");
    }

    return entityManager
        .createQuery(
            "select assignment from FulfillmentAssignment assignment "
                + "where assignment.store.id = :storeId and assignment.product.id = :productId "
                + "and assignment.warehouse.archivedAt is null",
            FulfillmentAssignment.class)
        .setParameter("storeId", storeId)
        .setParameter("productId", productId)
        .getResultList()
        .stream()
        .map(FulfillmentAssignmentService::toResponse)
        .toList();
  }

  @Transactional
  public void remove(long storeId, long productId, String warehouseId) {
    FulfillmentAssignment assignment =
        entityManager
            .createQuery(
                "select assignment from FulfillmentAssignment assignment "
                    + "where assignment.store.id = :storeId and assignment.product.id = :productId "
                    + "and assignment.warehouse.id = :warehouseId",
                FulfillmentAssignment.class)
            .setParameter("storeId", storeId)
            .setParameter("productId", productId)
            .setParameter("warehouseId", warehouseId)
            .getResultList()
            .stream()
            .findFirst()
            .orElseThrow(
                () -> new NotFoundException("Fulfillment assignment does not exist."));
    entityManager.remove(assignment);
  }

  @Transactional
  public void removeForProduct(long productId) {
    entityManager
        .createQuery(
            "delete from FulfillmentAssignment assignment where assignment.product.id = :id")
        .setParameter("id", productId)
        .executeUpdate();
  }

  @Transactional
  public void removeForStore(long storeId) {
    entityManager
        .createQuery("delete from FulfillmentAssignment assignment where assignment.store.id = :id")
        .setParameter("id", storeId)
        .executeUpdate();
  }

  private long count(String jpql, Long storeId, Long productId) {
    return count(jpql, storeId, productId, null);
  }

  private long count(String jpql, Long storeId, Long productId, String warehouseId) {
    var query = entityManager.createQuery(jpql, Long.class);
    if (storeId != null) {
      query.setParameter("storeId", storeId);
    }
    if (productId != null) {
      query.setParameter("productId", productId);
    }
    if (warehouseId != null) {
      query.setParameter("warehouseId", warehouseId);
    }
    return query.getSingleResult();
  }

  private boolean isAlreadyFulfilledByStore(long storeId, String warehouseId) {
    return count(
            "select count(assignment.id) from FulfillmentAssignment assignment "
                + "where assignment.store.id = :storeId and assignment.warehouse.id = :warehouseId "
                + "and assignment.warehouse.archivedAt is null",
            storeId,
            null,
            warehouseId)
        > 0;
  }

  private boolean isAlreadyFulfilledByWarehouse(String warehouseId, long productId) {
    return count(
            "select count(assignment.id) from FulfillmentAssignment assignment "
                + "where assignment.warehouse.id = :warehouseId and assignment.product.id = :productId "
                + "and assignment.warehouse.archivedAt is null",
            null,
            productId,
            warehouseId)
        > 0;
  }

  private static FulfillmentAssignmentResponse toResponse(FulfillmentAssignment assignment) {
    return FulfillmentAssignmentResponse.builder()
        .storeId(assignment.store.id)
        .productId(assignment.product.id)
        .warehouseId(assignment.warehouse.id)
        .build();
  }

  private WebApplicationException conflict(String message) {
    return new WebApplicationException(message, Response.Status.CONFLICT);
  }
}
