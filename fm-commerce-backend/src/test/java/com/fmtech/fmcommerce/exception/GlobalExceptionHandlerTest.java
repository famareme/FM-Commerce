package com.fmtech.fmcommerce.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
void shouldReturn404WhenProductIsNotFound() {

    ProductNotFoundException exception =
            new ProductNotFoundException(999L);

    ResponseEntity<GlobalExceptionHandler.ApiError> response =
            handler.handleProductNotFound(exception);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(404, response.getBody().status());
    assertEquals("Not Found", response.getBody().error());
    assertEquals("Product not found with id: 999",
            response.getBody().message());
    assertNotNull(response.getBody().timestamp());
}

    @Test
    void shouldReturn400WhenValidationFails() throws NoSuchMethodException {

        Object target = new Object();

        BindingResult bindingResult =
                new BeanPropertyBindingResult(target, "request");

        bindingResult.addError(new FieldError(
                "request",
                "name",
                "Le nom est obligatoire."
        ));

        bindingResult.addError(new FieldError(
                "request",
                "price",
                "Le prix doit être positif."
        ));

        Method method = TestController.class.getDeclaredMethod("testMethod");

        MethodParameter parameter = new MethodParameter(method, -1);

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(parameter, bindingResult);

        ResponseEntity<GlobalExceptionHandler.ApiError> response =
                handler.handleValidationErrors(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().status());
        assertEquals("Bad Request", response.getBody().error());
        assertEquals(
                "Le nom est obligatoire.; Le prix doit être positif.",
                response.getBody().message()
        );
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void shouldReturn500WhenUnexpectedExceptionOccurs() {

        Exception exception = new RuntimeException("Unexpected error");

        ResponseEntity<GlobalExceptionHandler.ApiError> response =
                handler.handleGlobalException(exception);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().status());
        assertEquals("Internal Server Error", response.getBody().error());
        assertEquals(
                "An unexpected error occurred. Please try again later.",
                response.getBody().message()
        );
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void shouldReturn409WhenIllegalArgumentOccurs() {

        IllegalArgumentException exception =
                new IllegalArgumentException(
                        "Cette adresse courriel est déjà utilisée."
                );

        ResponseEntity<GlobalExceptionHandler.ApiError> response =
                handler.handleIllegalArgument(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().status());
        assertEquals("Conflict", response.getBody().error());
        assertEquals(
                "Cette adresse courriel est déjà utilisée.",
                response.getBody().message()
        );
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void shouldReturn401WhenAuthenticationFails() {

        BadCredentialsException exception =
                new BadCredentialsException("Bad credentials");

        ResponseEntity<GlobalExceptionHandler.ApiError> response =
                handler.handleAuthenticationException(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(401, response.getBody().status());
        assertEquals("Unauthorized", response.getBody().error());
        assertEquals(
                "Adresse courriel ou mot de passe incorrect.",
                response.getBody().message()
        );
        assertNotNull(response.getBody().timestamp());
    }

    static class TestController {
        void testMethod() {
        }
    }


    @Test
        void shouldReturn400WhenOrderExceptionOccurs() {

        OrderException exception =
                new OrderException("Insufficient stock for product: Laptop Dell");

        ResponseEntity<GlobalExceptionHandler.ApiError> response =
                handler.handleOrderException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().status());
        assertEquals("Bad Request", response.getBody().error());
        assertEquals(
                "Insufficient stock for product: Laptop Dell",
                response.getBody().message()
        );
        assertNotNull(response.getBody().timestamp());
        }

				@Test
				void shouldReturn502WhenPaymentExceptionOccurs() {

						PaymentException exception =
										new PaymentException("Stripe payment service unavailable");

						ResponseEntity<GlobalExceptionHandler.ApiError> response =
										handler.handlePaymentException(exception);

						assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
						assertNotNull(response.getBody());
						assertEquals(502, response.getBody().status());
						assertEquals("Bad Gateway", response.getBody().error());
						assertEquals(
										"Stripe payment service unavailable",
										response.getBody().message()
						);
						assertNotNull(response.getBody().timestamp());
				}
}
