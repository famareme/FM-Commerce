
package com.fmtech.fmcommerce.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class OrderItemRequest {

    @NotNull(message = "L'identifiant du produit est obligatoire.")
    private Long productId;

    @NotNull(message = "La quantité est obligatoire.")
    @Positive(message = "La quantité doit être supérieure à zéro.")
    private Integer quantity;

    public OrderItemRequest() {
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
