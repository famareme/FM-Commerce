package com.fmtech.fmcommerce.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.fmtech.fmcommerce.entity.DeliveryMethod;
import com.fmtech.fmcommerce.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderResponseTest {

  @Test
  void shouldCreateOrderResponseAndManageAllFields() {

    OrderResponse response = new OrderResponse();

    LocalDateTime orderDate = LocalDateTime.now();
    BigDecimal totalAmount = new BigDecimal("1799.98");
    List<OrderItemResponse> items = List.of(new OrderItemResponse());

    response.setId(1L);
    response.setOrderDate(orderDate);
    response.setStatus(OrderStatus.PENDING);
    response.setTotalAmount(totalAmount);
    response.setFirstName("Fatou");
    response.setLastName("Seck");
    response.setEmail("client@test.com");
    response.setPhone("5141234567");
    response.setShippingAddress("123 Rue Principale");
    response.setCity("Montréal");
    response.setProvince("Québec");
    response.setPostalCode("H1A 1A1");
    response.setItems(items);

    assertEquals(1L, response.getId());
    assertEquals(orderDate, response.getOrderDate());
    assertEquals(OrderStatus.PENDING, response.getStatus());
    assertEquals(totalAmount, response.getTotalAmount());
    assertEquals("Fatou", response.getFirstName());
    assertEquals("Seck", response.getLastName());
    assertEquals("client@test.com", response.getEmail());
    assertEquals("5141234567", response.getPhone());
    assertEquals("123 Rue Principale", response.getShippingAddress());
    assertEquals("Montréal", response.getCity());
    assertEquals("Québec", response.getProvince());
    assertEquals("H1A 1A1", response.getPostalCode());
    assertSame(items, response.getItems());
  }

  @Test
  void shouldGetDeliveryMethod() {
    OrderResponse response = new OrderResponse();
    response.setDeliveryMethod(DeliveryMethod.DELIVERY);

    assertEquals(DeliveryMethod.DELIVERY, response.getDeliveryMethod());
  }
}
