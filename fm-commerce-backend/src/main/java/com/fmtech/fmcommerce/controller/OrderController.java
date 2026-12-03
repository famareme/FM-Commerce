package com.fmtech.fmcommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.dto.OrderResponse;
import com.fmtech.fmcommerce.service.OrderService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.security.access.prepost.PreAuthorize;

import com.fmtech.fmcommerce.dto.OrderStatusRequest;

@RestController
@RequestMapping("/api/orders")
@Tag(
    name = "Orders",
    description = "API for managing customer orders in FM-Commerce"
)
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ==========================================
    // POST : créer une nouvelle commande
    // ==========================================

    @Operation(
        summary = "Create an order",
        description = "Creates an order for the authenticated customer."
    )
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request,
            Authentication authentication) {

        String userEmail = authentication.getName();

        OrderResponse response = orderService.createOrder(
                request,
                userEmail
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
// GET : récupérer les commandes du client
// ==========================================

    @Operation(
        summary = "Get customer orders",
        description = "Retrieves all orders belonging to the authenticated customer."
    )
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            Authentication authentication) {

        String userEmail = authentication.getName();

        List<OrderResponse> orders = orderService.getMyOrders(userEmail);

        return ResponseEntity.ok(orders);
    }

    // ==========================================
    // GET : récupérer toutes les commandes (ADMIN)
    // ==========================================

    @Operation(
        summary = "Get all orders",
        description = "Retrieves all orders. Accessible to administrators only."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {

        List<OrderResponse> orders = orderService.getAllOrders();

        return ResponseEntity.ok(orders);
    }

    // ==========================================
    // PATCH : modifier le statut d'une commande (ADMIN)
    // ==========================================

    @Operation(
        summary = "Update order status",
        description = "Updates an order status. Accessible to administrators only."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusRequest request) {

        OrderResponse response =
                orderService.updateOrderStatus(id, request.getStatus());

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // PATCH : annuler une commande client
    // ==========================================

    @Operation(
        summary = "Cancel an order",
        description = "Cancels an eligible order belonging to the authenticated customer."
    )
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long id,
            Authentication authentication) {

        String userEmail = authentication.getName();

        OrderResponse response = orderService.cancelOrder(id, userEmail);

        return ResponseEntity.ok(response);
    }
}