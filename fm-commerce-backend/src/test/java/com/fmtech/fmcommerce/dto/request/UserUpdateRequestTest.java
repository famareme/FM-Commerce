package com.fmtech.fmcommerce.dto.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class UserUpdateRequestTest {

  private static ValidatorFactory validatorFactory;
  private static Validator validator;

  @BeforeAll
  static void setUp() {
    validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    validatorFactory.close();
  }

  @Test
  void shouldGetAndSetAllFields() {
    UserUpdateRequest request = new UserUpdateRequest();

    request.setFirstName("Fatou");
    request.setLastName("Seck");
    request.setPhone("5141234567");
    request.setAddress("123 Rue Principale");
    request.setCity("Montreal");
    request.setProvince("Quebec");
    request.setPostalCode("H2X 1Y4");

    assertEquals("Fatou", request.getFirstName());
    assertEquals("Seck", request.getLastName());
    assertEquals("5141234567", request.getPhone());
    assertEquals("123 Rue Principale", request.getAddress());
    assertEquals("Montreal", request.getCity());
    assertEquals("Quebec", request.getProvince());
    assertEquals("H2X 1Y4", request.getPostalCode());
  }

  @Test
  void shouldAcceptValidRequest() {
    UserUpdateRequest request = validRequest();

    assertTrue(validator.validate(request).isEmpty());
  }

  @Test
  void shouldRejectBlankRequiredFields() {
    UserUpdateRequest request = validRequest();

    request.setFirstName(" ");
    request.setLastName("");
    request.setAddress(" ");
    request.setCity("");
    request.setProvince(" ");
    request.setPostalCode("");

    assertFalse(validator.validate(request).isEmpty());
    assertEquals(7, validator.validate(request).size());
  }

  @Test
  void shouldRejectInvalidCanadianPostalCode() {
    UserUpdateRequest request = validRequest();
    request.setPostalCode("123 ABC");

    assertTrue(
        validator.validate(request).stream()
            .anyMatch(error -> error.getPropertyPath().toString().equals("postalCode")));
  }

  @Test
  void shouldAcceptPostalCodeWithSpaceOrHyphen() {
    UserUpdateRequest request = validRequest();

    request.setPostalCode("H2X-1Y4");
    assertTrue(validator.validate(request).isEmpty());

    request.setPostalCode("H2X1Y4");
    assertTrue(validator.validate(request).isEmpty());
  }

  @Test
  void shouldRejectFieldsExceedingMaximumLength() {
    UserUpdateRequest request = validRequest();

    request.setFirstName("A".repeat(101));
    request.setLastName("A".repeat(101));
    request.setPhone("1".repeat(31));
    request.setAddress("A".repeat(256));
    request.setCity("A".repeat(101));
    request.setProvince("A".repeat(101));

    assertEquals(6, validator.validate(request).size());
  }

  private UserUpdateRequest validRequest() {
    UserUpdateRequest request = new UserUpdateRequest();

    request.setFirstName("Fatou");
    request.setLastName("Seck");
    request.setPhone("5141234567");
    request.setAddress("123 Rue Principale");
    request.setCity("Montreal");
    request.setProvince("Quebec");
    request.setPostalCode("H2X 1Y4");

    return request;
  }
}
