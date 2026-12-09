
package com.warehouse.api.beans;

import javax.annotation.processing.Generated;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "name",
    "quantityProductsInStock",
    "id"
})
@Generated("jsonschema2pojo")
public class Store {

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("name")
    private String name;
    @JsonProperty("quantityProductsInStock")
    private Integer quantityProductsInStock;
    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("id")
    private Long id;

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("name")
    public String getName() {
        return name;
    }

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("name")
    public void setName(String name) {
        this.name = name;
    }

    @JsonProperty("quantityProductsInStock")
    public Integer getQuantityProductsInStock() {
        return quantityProductsInStock;
    }

    @JsonProperty("quantityProductsInStock")
    public void setQuantityProductsInStock(Integer quantityProductsInStock) {
        this.quantityProductsInStock = quantityProductsInStock;
    }

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("id")
    public Long getId() {
        return id;
    }

    /**
     * 
     * (Required)
     * 
     */
    @JsonProperty("id")
    public void setId(Long id) {
        this.id = id;
    }

}
