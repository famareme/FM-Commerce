
package com.fmtech.fmcommerce.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class OrderItemTest {

    @Test
    void shouldCreateOrderItemAndManageAllFields() {

        OrderItem orderItem = new OrderItem();

        Order order = new Order();
        Product product = new Product();

        BigDecimal unitPrice = new BigDecimal("899.99");
        BigDecimal subtotal = new BigDecimal("1799.98");

        orderItem.setId(1L);
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(2);
        orderItem.setUnitPrice(unitPrice);
        orderItem.setSubtotal(subtotal);

        assertEquals(1L, orderItem.getId());
        assertSame(order, orderItem.getOrder());
        assertSame(product, orderItem.getProduct());
        assertEquals(2, orderItem.getQuantity());
        assertEquals(unitPrice, orderItem.getUnitPrice());
        assertEquals(subtotal, orderItem.getSubtotal());
    }
}
