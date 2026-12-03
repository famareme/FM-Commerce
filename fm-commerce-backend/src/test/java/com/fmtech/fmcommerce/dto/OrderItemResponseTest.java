
package com.fmtech.fmcommerce.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class OrderItemResponseTest {

    @Test
    void shouldCreateOrderItemResponseAndManageAllFields() {

        OrderItemResponse response = new OrderItemResponse();

        BigDecimal unitPrice = new BigDecimal("899.99");
        BigDecimal subtotal = new BigDecimal("1799.98");

        response.setProductId(1L);
        response.setProductName("Laptop Dell");
        response.setQuantity(2);
        response.setUnitPrice(unitPrice);
        response.setSubtotal(subtotal);

        assertEquals(1L, response.getProductId());
        assertEquals("Laptop Dell", response.getProductName());
        assertEquals(2, response.getQuantity());
        assertEquals(unitPrice, response.getUnitPrice());
        assertEquals(subtotal, response.getSubtotal());
    }
}
