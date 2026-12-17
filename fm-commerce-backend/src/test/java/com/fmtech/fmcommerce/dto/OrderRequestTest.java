package com.fmtech.fmcommerce.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fmtech.fmcommerce.entity.DeliveryMethod;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderRequestTest {

  @Test
  void shouldCreateAndAccessAllFields() {
    OrderRequest request = new OrderRequest();
    OrderItemRequest item = new OrderItemRequest();

    request.setFirstName("Fatou");
    request.setLastName("Seck");
    request.setEmail("fatou@test.com");
    request.setPhone("5145551234");
    request.setAddress("123 rue Principale");
    request.setCity("Montréal");
    request.setProvince("Québec");
    request.setPostalCode("H2X 1Y4");
    request.setDeliveryMethod(DeliveryMethod.DELIVERY);
    request.setItems(List.of(item));

    assertEquals("Fatou", request.getFirstName());
    assertEquals("Seck", request.getLastName());
    assertEquals("fatou@test.com", request.getEmail());
    assertEquals("5145551234", request.getPhone());
    assertEquals("123 rue Principale", request.getAddress());
    assertEquals("Montréal", request.getCity());
    assertEquals("Québec", request.getProvince());
    assertEquals("H2X 1Y4", request.getPostalCode());
    assertEquals(DeliveryMethod.DELIVERY, request.getDeliveryMethod());
    assertEquals(List.of(item), request.getItems());
  }

  @Test
  void shouldReturnTrueWhenDeliveryMethodIsNull() {
    OrderRequest request = new OrderRequest();

    assertTrue(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnTrueWhenDeliveryMethodIsPickup() {
    OrderRequest request = new OrderRequest();
    request.setDeliveryMethod(DeliveryMethod.PICKUP);

    assertTrue(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnTrueWhenDeliveryAddressIsValid() {
    OrderRequest request = createDeliveryRequest();

    assertTrue(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnFalseWhenAddressIsNull() {
    OrderRequest request = createDeliveryRequest();
    request.setAddress(null);

    assertFalse(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnFalseWhenAddressIsBlank() {
    OrderRequest request = createDeliveryRequest();
    request.setAddress("   ");

    assertFalse(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnFalseWhenCityIsNull() {
    OrderRequest request = createDeliveryRequest();
    request.setCity(null);

    assertFalse(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnFalseWhenCityIsBlank() {
    OrderRequest request = createDeliveryRequest();
    request.setCity("   ");

    assertFalse(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnFalseWhenProvinceIsNull() {
    OrderRequest request = createDeliveryRequest();
    request.setProvince(null);

    assertFalse(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnFalseWhenProvinceIsBlank() {
    OrderRequest request = createDeliveryRequest();
    request.setProvince("   ");

    assertFalse(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnFalseWhenPostalCodeIsNull() {
    OrderRequest request = createDeliveryRequest();
    request.setPostalCode(null);

    assertFalse(request.isShippingAddressValid());
  }

  @Test
  void shouldReturnFalseWhenPostalCodeIsInvalid() {
    OrderRequest request = createDeliveryRequest();
    request.setPostalCode("12345");

    assertFalse(request.isShippingAddressValid());
  }

  @Test
  void shouldAcceptPostalCodeWithSpace() {
    OrderRequest request = createDeliveryRequest();
    request.setPostalCode("H2X 1Y4");

    assertTrue(request.isShippingAddressValid());
  }

  @Test
  void shouldAcceptPostalCodeWithHyphen() {
    OrderRequest request = createDeliveryRequest();
    request.setPostalCode("H2X-1Y4");

    assertTrue(request.isShippingAddressValid());
  }

  private OrderRequest createDeliveryRequest() {
    OrderRequest request = new OrderRequest();
    request.setDeliveryMethod(DeliveryMethod.DELIVERY);
    request.setAddress("123 rue Principale");
    request.setCity("Montréal");
    request.setProvince("Québec");
    request.setPostalCode("H2X 1Y4");
    return request;
  }
}
