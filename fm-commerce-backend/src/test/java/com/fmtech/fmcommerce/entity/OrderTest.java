
package com.fmtech.fmcommerce.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class OrderTest {

    @Test
    void shouldCreateOrderAndManageAllFields() {

        Order order = new Order();
        User user = new User();
        LocalDateTime orderDate = LocalDateTime.now();
        BigDecimal totalAmount = new BigDecimal("1799.98");

        order.setId(1L);
        order.setUser(user);
        order.setFirstName("Fatou");
        order.setLastName("Seck");
        order.setEmail("client@test.com");
        order.setPhone("5141234567");
        order.setOrderDate(orderDate);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setTotalAmount(totalAmount);
        order.setShippingAddress("123 Rue Principale");
        order.setCity("Montréal");
        order.setProvince("Québec");
        order.setPostalCode("H1A 1A1");

        assertEquals(1L, order.getId());
        assertSame(user, order.getUser());
        assertEquals("Fatou", order.getFirstName());
        assertEquals("Seck", order.getLastName());
        assertEquals("client@test.com", order.getEmail());
        assertEquals("5141234567", order.getPhone());
        assertEquals(orderDate, order.getOrderDate());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(totalAmount, order.getTotalAmount());
        assertEquals("123 Rue Principale", order.getShippingAddress());
        assertEquals("Montréal", order.getCity());
        assertEquals("Québec", order.getProvince());
        assertEquals("H1A 1A1", order.getPostalCode());

        assertNotNull(order.getItems());
        assertEquals(0, order.getItems().size());
    }

    @Test
    void shouldAddItemAndSetItsOrder() {

        Order order = new Order();
        OrderItem item = new OrderItem();

        order.addItem(item);

        assertEquals(1, order.getItems().size());
        assertSame(item, order.getItems().get(0));
        assertSame(order, item.getOrder());
    }

    @Test
    void shouldSetItems() {

        Order order = new Order();
        List<OrderItem> items = new ArrayList<>();

        OrderItem item = new OrderItem();
        items.add(item);

        order.setItems(items);

        assertSame(items, order.getItems());
        assertEquals(1, order.getItems().size());
    }
}
