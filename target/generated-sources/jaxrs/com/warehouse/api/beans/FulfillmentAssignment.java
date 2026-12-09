
package com.warehouse.api.beans;

import java.util.UUID;
import javax.annotation.processing.Generated;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "storeId",
    "productId",
    "warehouseId"
})
@Generated("jsonschema2pojo")
public class FulfillmentAssignment {

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("storeId")
    private Long storeId;
    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("productId")
    private Long productId;
    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("warehouseId")
    private UUID warehouseId;

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("storeId")
    public Long getStoreId() {
        return storeId;
    }

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("storeId")
    public void setStoreId(Long storeId) {
        this.storeId = storeId;
    }

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("productId")
    public Long getProductId() {
        return productId;
    }

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("productId")
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("warehouseId")
    public UUID getWarehouseId() {
        return warehouseId;
    }

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("warehouseId")
    public void setWarehouseId(UUID warehouseId) {
        this.warehouseId = warehouseId;
    }

}
