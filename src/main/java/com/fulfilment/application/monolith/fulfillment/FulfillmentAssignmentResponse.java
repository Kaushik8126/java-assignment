package com.fulfilment.application.monolith.fulfillment;

public class FulfillmentAssignmentResponse {

  private final Long storeId;
  private final Long productId;
  private final String warehouseId;

  private FulfillmentAssignmentResponse(Long storeId, Long productId, String warehouseId) {
    this.storeId = storeId;
    this.productId = productId;
    this.warehouseId = warehouseId;
  }

  public Long getStoreId() {
    return storeId;
  }

  public Long getProductId() {
    return productId;
  }

  public String getWarehouseId() {
    return warehouseId;
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private Long storeId;
    private Long productId;
    private String warehouseId;

    private Builder() {}

    public Builder storeId(Long storeId) {
      this.storeId = storeId;
      return this;
    }

    public Builder productId(Long productId) {
      this.productId = productId;
      return this;
    }

    public Builder warehouseId(String warehouseId) {
      this.warehouseId = warehouseId;
      return this;
    }

    public FulfillmentAssignmentResponse build() {
      return new FulfillmentAssignmentResponse(storeId, productId, warehouseId);
    }
  }
}
