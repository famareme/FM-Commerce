
package com.fmtech.fmcommerce.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.dto.OrderResponse;
import com.fmtech.fmcommerce.entity.OrderStatus;
import com.fmtech.fmcommerce.service.OrderService;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fmtech.fmcommerce.dto.OrderStatusRequest;

import java.util.List;

class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private OrderController orderController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCreateOrderSuccessfully() {

        // Arrange
        OrderRequest request = new OrderRequest();

        OrderResponse serviceResponse = new OrderResponse();
        serviceResponse.setId(1L);
        serviceResponse.setOrderDate(LocalDateTime.now());
        serviceResponse.setStatus(OrderStatus.PENDING);
        serviceResponse.setTotalAmount(new BigDecimal("1799.98"));

        when(authentication.getName())
                .thenReturn("client@test.com");

        when(orderService.createOrder(request, "client@test.com"))
                .thenReturn(serviceResponse);

        // Act
        ResponseEntity<OrderResponse> response =
                orderController.createOrder(request, authentication);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals(
                new BigDecimal("1799.98"),
                response.getBody().getTotalAmount()
        );

        verify(authentication).getName();
        verify(orderService).createOrder(request, "client@test.com");
    }

    @Test
    void shouldGetCustomerOrdersSuccessfully() {

        // Arrange
        OrderResponse order = new OrderResponse();
        order.setId(1L);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(new BigDecimal("1799.98"));

        List<OrderResponse> orders = List.of(order);

        when(authentication.getName())
                .thenReturn("client@test.com");

        when(orderService.getMyOrders("client@test.com"))
                .thenReturn(orders);

        // Act
        ResponseEntity<List<OrderResponse>> response =
                orderController.getMyOrders(authentication);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getId());

        verify(authentication).getName();
        verify(orderService).getMyOrders("client@test.com");
    }

    @Test
    void shouldReturnEmptyListWhenCustomerHasNoOrders() {

        // Arrange
        when(authentication.getName())
                .thenReturn("client@test.com");

        when(orderService.getMyOrders("client@test.com"))
                .thenReturn(List.of());

        // Act
        ResponseEntity<List<OrderResponse>> response =
                orderController.getMyOrders(authentication);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(authentication).getName();
        verify(orderService).getMyOrders("client@test.com");
    }

    @Test
    void shouldCancelOrderSuccessfully() {

        // Arrange
        Long orderId = 1L;

        OrderResponse serviceResponse = new OrderResponse();
        serviceResponse.setId(orderId);
        serviceResponse.setStatus(OrderStatus.CANCELLED);
        serviceResponse.setTotalAmount(new BigDecimal("1799.98"));

        when(authentication.getName())
                .thenReturn("client@test.com");

        when(orderService.cancelOrder(orderId, "client@test.com"))
                .thenReturn(serviceResponse);

        // Act
        ResponseEntity<OrderResponse> response =
                orderController.cancelOrder(orderId, authentication);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(orderId, response.getBody().getId());
        assertEquals(OrderStatus.CANCELLED, response.getBody().getStatus());

        verify(authentication).getName();
        verify(orderService).cancelOrder(orderId, "client@test.com");
    }

    @Test
    void shouldGetAllOrdersSuccessfully() {

        // Arrange
        OrderResponse order1 = new OrderResponse();
        order1.setId(1L);
        order1.setStatus(OrderStatus.PENDING);

        OrderResponse order2 = new OrderResponse();
        order2.setId(2L);
        order2.setStatus(OrderStatus.CONFIRMED);

        List<OrderResponse> orders = List.of(order1, order2);

        when(orderService.getAllOrders())
                .thenReturn(orders);

        // Act
        ResponseEntity<List<OrderResponse>> response =
                orderController.getAllOrders();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getId());
        assertEquals(2L, response.getBody().get(1).getId());

        verify(orderService).getAllOrders();
    }

    @Test
    void shouldUpdateOrderStatusSuccessfully() {

        // Arrange
        Long orderId = 1L;

        OrderStatusRequest request = new OrderStatusRequest();
        request.setStatus(OrderStatus.CONFIRMED);

        OrderResponse serviceResponse = new OrderResponse();
        serviceResponse.setId(orderId);
        serviceResponse.setStatus(OrderStatus.CONFIRMED);

        when(orderService.updateOrderStatus(
                orderId,
                OrderStatus.CONFIRMED))
                .thenReturn(serviceResponse);

        // Act
        ResponseEntity<OrderResponse> response =
                orderController.updateOrderStatus(orderId, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(orderId, response.getBody().getId());
        assertEquals(OrderStatus.CONFIRMED, response.getBody().getStatus());

        verify(orderService).updateOrderStatus(
                orderId,
                OrderStatus.CONFIRMED);
    }
}
