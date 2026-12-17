package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fmtech.fmcommerce.dto.OrderItemRequest;
import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.dto.OrderResponse;
import com.fmtech.fmcommerce.entity.Order;
import com.fmtech.fmcommerce.entity.OrderItem;
import com.fmtech.fmcommerce.entity.OrderStatus;
import com.fmtech.fmcommerce.entity.Product;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.exception.OrderException;
import com.fmtech.fmcommerce.exception.ProductNotFoundException;
import com.fmtech.fmcommerce.repository.OrderRepository;
import com.fmtech.fmcommerce.repository.ProductRepository;
import com.fmtech.fmcommerce.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class OrderServiceTest {

  @Mock private OrderRepository orderRepository;

  @Mock private ProductRepository productRepository;

  @Mock private UserRepository userRepository;

  @InjectMocks private OrderService orderService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateOrderSuccessfully() {

    // Arrange : préparer l'utilisateur
    User user = new User();

    when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));

    // Préparer le produit
    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");
    product.setPrice(new BigDecimal("899.99"));
    product.setStockQuantity(10);
    product.setActive(true);

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    // Préparer la demande de commande
    OrderItemRequest itemRequest = new OrderItemRequest();
    itemRequest.setProductId(1L);
    itemRequest.setQuantity(2);

    OrderRequest request = new OrderRequest();
    request.setFirstName("Fatou");
    request.setLastName("Seck");
    request.setEmail("client@test.com");
    request.setPhone("5141234567");
    request.setAddress("123 Rue Principale");
    request.setCity("Montréal");
    request.setProvince("Québec");
    request.setPostalCode("H2X 1Y4");
    request.setItems(List.of(itemRequest));

    when(orderRepository.save(any(Order.class)))
        .thenAnswer(invocation -> {
          Order order = invocation.getArgument(0);
          order.setId(1L);
          return order;
        });

    // Act : créer la commande
    OrderResponse response = orderService.createOrder(request, "client@test.com");

    // Assert : vérifier la réponse
    assertNotNull(response);
    assertEquals(1L, response.getId());
    assertEquals(OrderStatus.PENDING, response.getStatus());
    assertEquals(new BigDecimal("1799.98"), response.getTotalAmount());

    assertEquals("Fatou", response.getFirstName());
    assertEquals("Seck", response.getLastName());
    assertEquals("Montréal", response.getCity());

    assertEquals(1, response.getItems().size());
    assertEquals("Laptop Dell", response.getItems().get(0).getProductName());
    assertEquals(2, response.getItems().get(0).getQuantity());
    assertEquals(new BigDecimal("899.99"), response.getItems().get(0).getUnitPrice());
    assertEquals(new BigDecimal("1799.98"), response.getItems().get(0).getSubtotal());

    // Vérifier la diminution du stock
    assertEquals(8, product.getStockQuantity());

    // Vérifier les appels aux repositories
    verify(userRepository).findByEmail("client@test.com");
    verify(productRepository).findByIdWithLock(1L);
    verify(orderRepository).save(any(Order.class));
  }

  @Test
  void shouldCreateOrderEntitySuccessfullyWithoutSavingIt() {

    User user = new User();

    when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));

    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");
    product.setPrice(new BigDecimal("899.99"));
    product.setStockQuantity(10);
    product.setActive(true);

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    OrderItemRequest itemRequest = new OrderItemRequest();
    itemRequest.setProductId(1L);
    itemRequest.setQuantity(2);

    OrderRequest request = new OrderRequest();
    request.setFirstName("Fatou");
    request.setLastName("Seck");
    request.setEmail("client@test.com");
    request.setPhone("5141234567");
    request.setAddress("123 Rue Principale");
    request.setCity("Montréal");
    request.setProvince("Québec");
    request.setPostalCode("H2X 1Y4");
    request.setItems(List.of(itemRequest));

    Order order = orderService.createOrderEntity(request, "client@test.com");

    assertNotNull(order);
    assertEquals(user, order.getUser());
    assertEquals(OrderStatus.PENDING, order.getStatus());
    assertEquals(new BigDecimal("1799.98"), order.getTotalAmount());
    assertEquals("Fatou", order.getFirstName());
    assertEquals("Seck", order.getLastName());
    assertEquals("client@test.com", order.getEmail());
    assertEquals("5141234567", order.getPhone());
    assertEquals("123 Rue Principale", order.getShippingAddress());
    assertEquals("Montréal", order.getCity());
    assertEquals("Québec", order.getProvince());
    assertEquals("H2X 1Y4", order.getPostalCode());
    assertNotNull(order.getOrderDate());

    assertEquals(1, order.getItems().size());
    assertEquals(8, product.getStockQuantity());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldCreateAndSavePendingOrderSuccessfully() {

    User user = new User();

    when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));

    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");
    product.setPrice(new BigDecimal("899.99"));
    product.setStockQuantity(10);
    product.setActive(true);

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    OrderItemRequest itemRequest = new OrderItemRequest();
    itemRequest.setProductId(1L);
    itemRequest.setQuantity(2);

    OrderRequest request = new OrderRequest();
    request.setFirstName("Fatou");
    request.setLastName("Seck");
    request.setEmail("client@test.com");
    request.setPhone("5141234567");
    request.setAddress("123 Rue Principale");
    request.setCity("Montréal");
    request.setProvince("Québec");
    request.setPostalCode("H2X 1Y4");
    request.setItems(List.of(itemRequest));

    when(orderRepository.save(any(Order.class)))
        .thenAnswer(invocation -> {
          Order order = invocation.getArgument(0);
          order.setId(1L);
          return order;
        });

    Order order = orderService.createAndSavePendingOrder(request, "client@test.com");

    assertNotNull(order);
    assertEquals(1L, order.getId());
    assertEquals(user, order.getUser());
    assertEquals(OrderStatus.PENDING, order.getStatus());
    assertEquals(new BigDecimal("1799.98"), order.getTotalAmount());
    assertEquals(1, order.getItems().size());
    assertEquals(8, product.getStockQuantity());

    verify(userRepository).findByEmail("client@test.com");
    verify(productRepository).findByIdWithLock(1L);
    verify(orderRepository).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenCreatingAndSavingPendingOrderForUnknownUser() {

    when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

    OrderRequest request = new OrderRequest();

    assertThrows(
        OrderException.class,
        () -> orderService.createAndSavePendingOrder(request, "unknown@test.com"));

    verify(productRepository, never()).findByIdWithLock(any());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenCreatingOrderEntityForUnknownUser() {

    when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

    OrderRequest request = new OrderRequest();

    assertThrows(
        OrderException.class, () -> orderService.createOrderEntity(request, "unknown@test.com"));

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenStockIsInsufficient() {

    // Arrange : préparer l'utilisateur
    User user = new User();

    when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));

    // Préparer un produit avec un stock limité
    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");
    product.setPrice(new BigDecimal("899.99"));
    product.setStockQuantity(2);
    product.setActive(true);

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    // Préparer une demande de 5 unités
    OrderItemRequest itemRequest = new OrderItemRequest();
    itemRequest.setProductId(1L);
    itemRequest.setQuantity(5);

    OrderRequest request = new OrderRequest();
    request.setItems(List.of(itemRequest));

    // Act & Assert
    assertThrows(OrderException.class, () -> orderService.createOrder(request, "client@test.com"));

    // Vérifier que le stock n'a pas changé
    assertEquals(2, product.getStockQuantity());

    // Vérifier qu'aucune commande n'a été enregistrée
    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenProductDoesNotExist() {

    // Arrange
    User user = new User();

    when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));

    when(productRepository.findByIdWithLock(999L)).thenReturn(Optional.empty());

    OrderItemRequest itemRequest = new OrderItemRequest();
    itemRequest.setProductId(999L);
    itemRequest.setQuantity(1);

    OrderRequest request = new OrderRequest();
    request.setItems(List.of(itemRequest));

    // Act & Assert
    assertThrows(
        ProductNotFoundException.class, () -> orderService.createOrder(request, "client@test.com"));

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenProductIsInactive() {

    // Arrange
    User user = new User();

    when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));

    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");
    product.setPrice(new BigDecimal("899.99"));
    product.setStockQuantity(10);
    product.setActive(false);

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    OrderItemRequest itemRequest = new OrderItemRequest();
    itemRequest.setProductId(1L);
    itemRequest.setQuantity(1);

    OrderRequest request = new OrderRequest();
    request.setItems(List.of(itemRequest));

    // Act & Assert
    assertThrows(OrderException.class, () -> orderService.createOrder(request, "client@test.com"));

    assertEquals(10, product.getStockQuantity());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenUserDoesNotExist() {

    // Arrange
    when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

    OrderRequest request = new OrderRequest();

    // Act & Assert
    assertThrows(OrderException.class, () -> orderService.createOrder(request, "unknown@test.com"));

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldReturnCustomerOrdersSuccessfully() {

    // Arrange
    User user = new User();

    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(2);
    item.setUnitPrice(new BigDecimal("899.99"));
    item.setSubtotal(new BigDecimal("1799.98"));

    Order order = new Order();
    order.setId(1L);
    order.setUser(user);
    order.setOrderDate(LocalDateTime.now());
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("1799.98"));
    order.setItems(List.of(item));

    when(orderRepository.findByUserEmailOrderByOrderDateDesc("client@test.com"))
        .thenReturn(List.of(order));

    // Act
    List<OrderResponse> responses = orderService.getMyOrders("client@test.com");

    // Assert
    assertEquals(1, responses.size());
    assertEquals(1L, responses.get(0).getId());
    assertEquals(OrderStatus.PENDING, responses.get(0).getStatus());
    assertEquals(new BigDecimal("1799.98"), responses.get(0).getTotalAmount());
    assertEquals(1, responses.get(0).getItems().size());
    assertEquals("Laptop Dell", responses.get(0).getItems().get(0).getProductName());
    assertEquals(2, responses.get(0).getItems().get(0).getQuantity());

    verify(orderRepository).findByUserEmailOrderByOrderDateDesc("client@test.com");
  }

  @Test
  void shouldReturnEmptyListWhenCustomerHasNoOrders() {

    // Arrange
    when(orderRepository.findByUserEmailOrderByOrderDateDesc("client@test.com"))
        .thenReturn(List.of());

    // Act
    List<OrderResponse> responses = orderService.getMyOrders("client@test.com");

    // Assert
    assertNotNull(responses);
    assertEquals(0, responses.size());

    verify(orderRepository).findByUserEmailOrderByOrderDateDesc("client@test.com");
  }

  @Test
  void shouldCancelPendingOrderSuccessfully() {

    // Arrange
    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");
    product.setStockQuantity(8);
    product.setPrice(new BigDecimal("899.99"));

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(2);
    item.setUnitPrice(new BigDecimal("899.99"));
    item.setSubtotal(new BigDecimal("1799.98"));

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("1799.98"));
    order.setItems(List.of(item));

    when(orderRepository.findByIdAndUserEmailWithLock(1L, "client@test.com"))
        .thenReturn(Optional.of(order));

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    when(orderRepository.save(any(Order.class))).thenReturn(order);

    // Act
    OrderResponse response = orderService.cancelOrder(1L, "client@test.com");

    // Assert
    assertNotNull(response);
    assertEquals(1L, response.getId());
    assertEquals(OrderStatus.CANCELLED, response.getStatus());

    // Vérifier la restauration du stock
    assertEquals(10, product.getStockQuantity());

    verify(orderRepository).findByIdAndUserEmailWithLock(1L, "client@test.com");

    verify(productRepository).findByIdWithLock(1L);
    verify(orderRepository).save(order);
  }

  @Test
  void shouldCancelConfirmedOrderSuccessfully() {

    // Arrange
    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");
    product.setStockQuantity(5);
    product.setPrice(new BigDecimal("899.99"));

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(3);
    item.setUnitPrice(new BigDecimal("899.99"));
    item.setSubtotal(new BigDecimal("2699.97"));

    Order order = new Order();
    order.setId(2L);
    order.setStatus(OrderStatus.CONFIRMED);
    order.setTotalAmount(new BigDecimal("2699.97"));
    order.setItems(List.of(item));

    when(orderRepository.findByIdAndUserEmailWithLock(2L, "client@test.com"))
        .thenReturn(Optional.of(order));

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    when(orderRepository.save(any(Order.class))).thenReturn(order);

    // Act
    OrderResponse response = orderService.cancelOrder(2L, "client@test.com");

    // Assert
    assertNotNull(response);
    assertEquals(OrderStatus.CANCELLED, response.getStatus());

    assertEquals(8, product.getStockQuantity());

    verify(orderRepository).findByIdAndUserEmailWithLock(2L, "client@test.com");

    verify(productRepository).findByIdWithLock(1L);
    verify(orderRepository).save(order);
  }

  @Test
  void shouldThrowExceptionWhenCancellingProcessingOrder() {

    // Arrange
    Order order = new Order();
    order.setId(3L);
    order.setStatus(OrderStatus.PROCESSING);

    when(orderRepository.findByIdAndUserEmailWithLock(3L, "client@test.com"))
        .thenReturn(Optional.of(order));

    // Act & Assert
    assertThrows(OrderException.class, () -> orderService.cancelOrder(3L, "client@test.com"));

    verify(orderRepository).findByIdAndUserEmailWithLock(3L, "client@test.com");

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenCancellingShippedOrder() {

    // Arrange
    Order order = new Order();
    order.setId(4L);
    order.setStatus(OrderStatus.SHIPPED);

    when(orderRepository.findByIdAndUserEmailWithLock(4L, "client@test.com"))
        .thenReturn(Optional.of(order));

    // Act & Assert
    assertThrows(OrderException.class, () -> orderService.cancelOrder(4L, "client@test.com"));

    verify(orderRepository).findByIdAndUserEmailWithLock(4L, "client@test.com");

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenCancellingDeliveredOrder() {

    // Arrange
    Order order = new Order();
    order.setId(5L);
    order.setStatus(OrderStatus.DELIVERED);

    when(orderRepository.findByIdAndUserEmailWithLock(5L, "client@test.com"))
        .thenReturn(Optional.of(order));

    // Act & Assert
    assertThrows(OrderException.class, () -> orderService.cancelOrder(5L, "client@test.com"));

    verify(orderRepository).findByIdAndUserEmailWithLock(5L, "client@test.com");

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenCancellingAlreadyCancelledOrder() {

    // Arrange
    Order order = new Order();
    order.setId(6L);
    order.setStatus(OrderStatus.CANCELLED);

    when(orderRepository.findByIdAndUserEmailWithLock(6L, "client@test.com"))
        .thenReturn(Optional.of(order));

    // Act & Assert
    assertThrows(OrderException.class, () -> orderService.cancelOrder(6L, "client@test.com"));

    verify(orderRepository).findByIdAndUserEmailWithLock(6L, "client@test.com");

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenOrderDoesNotExistForUser() {

    // Arrange
    when(orderRepository.findByIdAndUserEmailWithLock(99L, "client@test.com"))
        .thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(OrderException.class, () -> orderService.cancelOrder(99L, "client@test.com"));

    verify(orderRepository).findByIdAndUserEmailWithLock(99L, "client@test.com");

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenProductDoesNotExistDuringCancellation() {

    // Arrange
    Product product = new Product();
    product.setId(10L);

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(2);

    Order order = new Order();
    order.setId(7L);
    order.setStatus(OrderStatus.PENDING);
    order.setItems(List.of(item));

    when(orderRepository.findByIdAndUserEmailWithLock(7L, "client@test.com"))
        .thenReturn(Optional.of(order));

    when(productRepository.findByIdWithLock(10L)).thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
        ProductNotFoundException.class, () -> orderService.cancelOrder(7L, "client@test.com"));

    verify(orderRepository).findByIdAndUserEmailWithLock(7L, "client@test.com");

    verify(productRepository).findByIdWithLock(10L);

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldReturnAllOrdersSortedByDateDescending() {

    // Arrange
    Order olderOrder = new Order();
    olderOrder.setId(1L);
    olderOrder.setOrderDate(LocalDateTime.of(2026, 11, 28, 10, 0));
    olderOrder.setStatus(OrderStatus.PENDING);
    olderOrder.setTotalAmount(new BigDecimal("899.99"));
    olderOrder.setItems(List.of());

    Order newerOrder = new Order();
    newerOrder.setId(2L);
    newerOrder.setOrderDate(LocalDateTime.of(2026, 12, 1, 10, 0));
    newerOrder.setStatus(OrderStatus.CONFIRMED);
    newerOrder.setTotalAmount(new BigDecimal("1799.98"));
    newerOrder.setItems(List.of());

    when(orderRepository.findAll()).thenReturn(List.of(olderOrder, newerOrder));

    // Act
    List<OrderResponse> responses = orderService.getAllOrders();

    // Assert
    assertNotNull(responses);
    assertEquals(2, responses.size());

    assertEquals(2L, responses.get(0).getId());
    assertEquals(1L, responses.get(1).getId());

    assertEquals(OrderStatus.CONFIRMED, responses.get(0).getStatus());
    assertEquals(OrderStatus.PENDING, responses.get(1).getStatus());

    verify(orderRepository).findAll();
  }

  @Test
  void shouldReturnEmptyListWhenThereAreNoOrders() {

    // Arrange
    when(orderRepository.findAll()).thenReturn(List.of());

    // Act
    List<OrderResponse> responses = orderService.getAllOrders();

    // Assert
    assertNotNull(responses);
    assertEquals(0, responses.size());

    verify(orderRepository).findAll();
  }

  @Test
  void shouldUpdateOrderStatusFromPendingToConfirmedSuccessfully() {

    // Arrange
    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.PENDING);
    order.setItems(List.of());

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));

    when(orderRepository.save(any(Order.class))).thenReturn(order);

    // Act
    OrderResponse response = orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED);

    // Assert
    assertNotNull(response);
    assertEquals(1L, response.getId());
    assertEquals(OrderStatus.CONFIRMED, response.getStatus());

    verify(orderRepository).findByIdWithLock(1L);
    verify(orderRepository).save(order);
  }

  @Test
  void shouldThrowExceptionWhenOrderDoesNotExistDuringStatusUpdate() {

    // Arrange
    when(orderRepository.findByIdWithLock(99L)).thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
        OrderException.class, () -> orderService.updateOrderStatus(99L, OrderStatus.CONFIRMED));

    verify(orderRepository).findByIdWithLock(99L);
    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenProductDoesNotExistDuringStatusUpdate() {

    // Arrange
    Product product = new Product();
    product.setId(99L);

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(2);

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.PENDING);
    order.setItems(List.of(item));

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));

    when(productRepository.findByIdWithLock(99L)).thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
        ProductNotFoundException.class,
        () -> orderService.updateOrderStatus(1L, OrderStatus.CANCELLED));

    verify(productRepository).findByIdWithLock(99L);
    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldCancelOrderSuccessfullyDuringStatusUpdate() {

    // Arrange
    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop");
    product.setStockQuantity(3);

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(2);
    item.setUnitPrice(new BigDecimal("100.00"));
    item.setSubtotal(new BigDecimal("200.00"));

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.PENDING);
    order.setItems(List.of(item));

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    when(orderRepository.save(any(Order.class))).thenReturn(order);

    // Act
    OrderResponse response = orderService.updateOrderStatus(1L, OrderStatus.CANCELLED);

    // Assert
    assertNotNull(response);
    assertEquals(OrderStatus.CANCELLED, response.getStatus());
    assertEquals(5, product.getStockQuantity());

    verify(productRepository).findByIdWithLock(1L);
    verify(orderRepository).save(order);
  }

  @Test
  void shouldRejectInvalidStatusTransitions() {

    // PENDING -> PROCESSING
    assertInvalidStatusTransition(OrderStatus.PENDING, OrderStatus.PROCESSING);

    // CONFIRMED -> SHIPPED
    assertInvalidStatusTransition(OrderStatus.CONFIRMED, OrderStatus.SHIPPED);

    // PROCESSING -> DELIVERED
    assertInvalidStatusTransition(OrderStatus.PROCESSING, OrderStatus.DELIVERED);

    // SHIPPED -> CANCELLED
    assertInvalidStatusTransition(OrderStatus.SHIPPED, OrderStatus.CANCELLED);

    // DELIVERED -> CANCELLED
    assertInvalidStatusTransition(OrderStatus.DELIVERED, OrderStatus.CANCELLED);

    // CANCELLED -> PENDING
    assertInvalidStatusTransition(OrderStatus.CANCELLED, OrderStatus.PENDING);
  }

  private void assertInvalidStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {

    Order order = new Order();
    order.setId(1L);
    order.setStatus(currentStatus);
    order.setItems(List.of());

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));

    assertThrows(OrderException.class, () -> orderService.updateOrderStatus(1L, newStatus));

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));

    org.mockito.Mockito.reset(orderRepository);
  }

  @Test
  void shouldAllowPendingOrderToBeCancelled() {

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.PENDING);
    order.setItems(List.of());

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));
    when(orderRepository.save(any(Order.class))).thenReturn(order);

    OrderResponse response = orderService.updateOrderStatus(1L, OrderStatus.CANCELLED);

    assertEquals(OrderStatus.CANCELLED, response.getStatus());
  }

  @Test
  void shouldAllowConfirmedOrderToBeCancelled() {

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.CONFIRMED);
    order.setItems(List.of());

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));
    when(orderRepository.save(any(Order.class))).thenReturn(order);

    OrderResponse response = orderService.updateOrderStatus(1L, OrderStatus.CANCELLED);

    assertEquals(OrderStatus.CANCELLED, response.getStatus());
  }

  @Test
  void shouldAllowConfirmedOrderToBeProcessed() {

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.CONFIRMED);
    order.setItems(List.of());

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));
    when(orderRepository.save(any(Order.class))).thenReturn(order);

    OrderResponse response = orderService.updateOrderStatus(1L, OrderStatus.PROCESSING);

    assertEquals(OrderStatus.PROCESSING, response.getStatus());
  }

  @Test
  void shouldAllowProcessingOrderToBeShipped() {

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.PROCESSING);
    order.setItems(List.of());

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));
    when(orderRepository.save(any(Order.class))).thenReturn(order);

    OrderResponse response = orderService.updateOrderStatus(1L, OrderStatus.SHIPPED);

    assertEquals(OrderStatus.SHIPPED, response.getStatus());
  }

  @Test
  void shouldAllowShippedOrderToBeDelivered() {

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.SHIPPED);
    order.setItems(List.of());

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));
    when(orderRepository.save(any(Order.class))).thenReturn(order);

    OrderResponse response = orderService.updateOrderStatus(1L, OrderStatus.DELIVERED);

    assertEquals(OrderStatus.DELIVERED, response.getStatus());
  }

  @Test
  void shouldCancelPendingOrderAndRestoreStock() {

    Product product = new Product();
    product.setId(1L);
    product.setStockQuantity(8);

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(2);

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.PENDING);
    order.setItems(List.of(item));

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));

    when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(product));

    orderService.cancelPendingOrder(1L);

    assertEquals(10, product.getStockQuantity());
    assertEquals(OrderStatus.CANCELLED, order.getStatus());

    verify(orderRepository).save(order);
  }

  @Test
  void shouldNotRestoreStockWhenOrderIsAlreadyCancelled() {

    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.CANCELLED);

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));

    orderService.cancelPendingOrder(1L);

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenOrderDoesNotExistDuringPendingCancellation() {

    when(orderRepository.findByIdWithLock(99L)).thenReturn(Optional.empty());

    assertThrows(OrderException.class, () -> orderService.cancelPendingOrder(99L));

    verify(productRepository, org.mockito.Mockito.never()).findByIdWithLock(any());

    verify(orderRepository, org.mockito.Mockito.never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenProductDoesNotExistDuringPendingCancellation() {
    Order order = new Order();
    order.setId(1L);
    order.setStatus(OrderStatus.PENDING);

    Product product = new Product();
    product.setId(10L);

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(2);

    order.setItems(List.of(item));

    when(orderRepository.findByIdWithLock(1L)).thenReturn(Optional.of(order));
    when(productRepository.findByIdWithLock(10L)).thenReturn(Optional.empty());

    assertThrows(ProductNotFoundException.class, () -> orderService.cancelPendingOrder(1L));

    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldSaveStripeSessionIdWhenOrderIsPending() {
    Order order = new Order();
    order.setId(42L);
    order.setStatus(OrderStatus.PENDING);

    when(orderRepository.findByIdWithLock(42L)).thenReturn(Optional.of(order));

    orderService.saveStripeSessionId(42L, "cs_test_123");

    assertEquals("cs_test_123", order.getStripeSessionId());
    verify(orderRepository).save(order);
  }

  @Test
  void shouldThrowExceptionWhenOrderDoesNotExistWhenSavingStripeSessionId() {
    when(orderRepository.findByIdWithLock(99L)).thenReturn(Optional.empty());

    assertThrows(OrderException.class, () -> orderService.saveStripeSessionId(99L, "cs_test_123"));

    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenOrderIsNotPendingWhenSavingStripeSessionId() {
    Order order = new Order();
    order.setId(42L);
    order.setStatus(OrderStatus.CONFIRMED);

    when(orderRepository.findByIdWithLock(42L)).thenReturn(Optional.of(order));

    assertThrows(OrderException.class, () -> orderService.saveStripeSessionId(42L, "cs_test_123"));

    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldConfirmStripePaymentSuccessfully() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    orderService.confirmStripePayment("cs_test_123");

    assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    verify(orderRepository).findByStripeSessionId("cs_test_123");
    verify(orderRepository).save(order);
  }

  @Test
  void shouldReconcileStripePaymentSuccessfully() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    orderService.reconcileStripePayment("cs_test_123", 43996L, "cad", "42", "42");

    assertEquals(OrderStatus.CONFIRMED, order.getStatus());

    verify(orderRepository).findByStripeSessionId("cs_test_123");
    verify(orderRepository).save(order);
    verify(productRepository, never()).findByIdWithLock(any());
  }

  @Test
  void shouldRejectStripePaymentWhenAmountDoesNotMatchOrder() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 39996L, "cad", "42", "42"));

    assertEquals(OrderStatus.PENDING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenCurrencyIsNotCad() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 43996L, "usd", "42", "42"));

    assertEquals(OrderStatus.PENDING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenMetadataOrderIdDoesNotMatch() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 43996L, "cad", "99", "42"));

    assertEquals(OrderStatus.PENDING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenClientReferenceIdDoesNotMatch() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 43996L, "cad", "42", "99"));

    assertEquals(OrderStatus.PENDING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldNotSaveOrderWhenStripePaymentIsAlreadyConfirmedDuringReconciliation() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.CONFIRMED);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    orderService.reconcileStripePayment("cs_test_123", 43996L, "cad", "42", "42");

    assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    verify(orderRepository).findByStripeSessionId("cs_test_123");
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenStripeSessionDoesNotExistDuringReconciliation() {
    when(orderRepository.findByStripeSessionId("cs_unknown")).thenReturn(Optional.empty());

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_unknown", 43996L, "cad", "42", "42"));

    verify(orderRepository).findByStripeSessionId("cs_unknown");
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenOrderIsCancelled() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.CANCELLED);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 43996L, "cad", "42", "42"));

    assertEquals(OrderStatus.CANCELLED, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenOrderIsProcessing() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PROCESSING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 43996L, "cad", "42", "42"));

    assertEquals(OrderStatus.PROCESSING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenAmountIsNull() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", null, "cad", "42", "42"));

    assertEquals(OrderStatus.PENDING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenCurrencyIsNull() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 43996L, null, "42", "42"));

    assertEquals(OrderStatus.PENDING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenMetadataOrderIdIsNull() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 43996L, "cad", null, "42"));

    assertEquals(OrderStatus.PENDING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldRejectStripePaymentWhenClientReferenceIdIsNull() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("439.96"));

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(
        OrderException.class,
        () -> orderService.reconcileStripePayment("cs_test_123", 43996L, "cad", "42", null));

    assertEquals(OrderStatus.PENDING, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldNotSaveOrderWhenStripePaymentIsAlreadyConfirmed() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.CONFIRMED);

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    orderService.confirmStripePayment("cs_test_123");

    assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenStripeSessionDoesNotExist() {
    when(orderRepository.findByStripeSessionId("cs_unknown")).thenReturn(Optional.empty());

    assertThrows(OrderException.class, () -> orderService.confirmStripePayment("cs_unknown"));

    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldThrowExceptionWhenStripePaymentOrderIsCancelled() {
    Order order = new Order();
    order.setId(42L);
    order.setStripeSessionId("cs_test_123");
    order.setStatus(OrderStatus.CANCELLED);

    when(orderRepository.findByStripeSessionId("cs_test_123")).thenReturn(Optional.of(order));

    assertThrows(OrderException.class, () -> orderService.confirmStripePayment("cs_test_123"));

    assertEquals(OrderStatus.CANCELLED, order.getStatus());
    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void shouldReturnCustomerOrderByIdSuccessfully() {

    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop Dell");

    OrderItem item = new OrderItem();
    item.setProduct(product);
    item.setQuantity(2);
    item.setUnitPrice(new BigDecimal("899.99"));
    item.setSubtotal(new BigDecimal("1799.98"));

    Order order = new Order();
    order.setId(1L);
    order.setOrderDate(LocalDateTime.now());
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(new BigDecimal("1799.98"));
    order.setItems(List.of(item));

    when(orderRepository.findByIdAndUserEmail(1L, "client@test.com"))
        .thenReturn(Optional.of(order));

    OrderResponse response = orderService.getMyOrder(1L, "client@test.com");

    assertNotNull(response);
    assertEquals(1L, response.getId());
    assertEquals(OrderStatus.PENDING, response.getStatus());
    assertEquals(new BigDecimal("1799.98"), response.getTotalAmount());
    assertEquals(1, response.getItems().size());
    assertEquals("Laptop Dell", response.getItems().get(0).getProductName());

    verify(orderRepository).findByIdAndUserEmail(1L, "client@test.com");
  }

  @Test
  void shouldThrowExceptionWhenCustomerOrderDoesNotExist() {

    when(orderRepository.findByIdAndUserEmail(99L, "client@test.com")).thenReturn(Optional.empty());

    assertThrows(OrderException.class, () -> orderService.getMyOrder(99L, "client@test.com"));

    verify(orderRepository).findByIdAndUserEmail(99L, "client@test.com");
  }

  @Test
  void shouldReturnStripeSessionIdSuccessfully() {

    when(orderRepository.findStripeSessionIdByIdAndUserEmail(42L, "client@test.com"))
        .thenReturn(Optional.of("cs_test_123"));

    String sessionId = orderService.getMyStripeSessionId(42L, "client@test.com");

    assertEquals("cs_test_123", sessionId);

    verify(orderRepository).findStripeSessionIdByIdAndUserEmail(42L, "client@test.com");
  }

  @Test
  void shouldThrowExceptionWhenStripeSessionIdDoesNotExist() {

    when(orderRepository.findStripeSessionIdByIdAndUserEmail(42L, "client@test.com"))
        .thenReturn(Optional.empty());

    assertThrows(
        OrderException.class, () -> orderService.getMyStripeSessionId(42L, "client@test.com"));

    verify(orderRepository).findStripeSessionIdByIdAndUserEmail(42L, "client@test.com");
  }

  @Test
  void shouldThrowExceptionWhenStripeSessionIdIsEmpty() {

    when(orderRepository.findStripeSessionIdByIdAndUserEmail(42L, "client@test.com"))
        .thenReturn(Optional.of(""));

    assertThrows(
        OrderException.class, () -> orderService.getMyStripeSessionId(42L, "client@test.com"));

    verify(orderRepository).findStripeSessionIdByIdAndUserEmail(42L, "client@test.com");
  }

  @Test
  void shouldThrowExceptionWhenStripeSessionIdContainsOnlyWhitespace() {

    when(orderRepository.findStripeSessionIdByIdAndUserEmail(42L, "client@test.com"))
        .thenReturn(Optional.of("   "));

    assertThrows(
        OrderException.class, () -> orderService.getMyStripeSessionId(42L, "client@test.com"));

    verify(orderRepository).findStripeSessionIdByIdAndUserEmail(42L, "client@test.com");
  }
}
