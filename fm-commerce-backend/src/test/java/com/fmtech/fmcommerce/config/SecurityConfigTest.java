package com.fmtech.fmcommerce.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fmtech.fmcommerce.security.JwtAuthenticationConverter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = SecurityConfigTest.TestController.class)
@Import({
  SecurityConfig.class,
  JwtAuthenticationConverter.class,
  SecurityConfigTest.TestController.class
})
class SecurityConfigTest {

  @Autowired private MockMvc mockMvc;
  /* @Autowired private RequestMappingHandlerMapping handlerMapping; */

  @MockitoBean private JwtDecoder jwtDecoder;

  @Test
  void shouldReturn401WhenUserIsNotAuthenticated() throws Exception {

    mockMvc
        .perform(get("/api/test-protected"))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.error").value("Unauthorized"))
        .andExpect(jsonPath("$.message").value("Authentification requise ou jeton JWT invalide."))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void shouldReturn403WhenUserDoesNotHaveAdminRole() throws Exception {

    mockMvc
        .perform(post("/api/products").with(user("client").roles("CLIENT")))
        .andExpect(status().isForbidden())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.status").value(403))
        .andExpect(jsonPath("$.error").value("Forbidden"))
        .andExpect(jsonPath("$.message").value("Vous n'avez pas les autorisations nécessaires."))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @RestController
  static class TestController {

    @GetMapping("/api/test-protected")
    public String protectedEndpoint() {
      return "Authenticated";
    }

    @PostMapping("/api/payments/admin/reconcile/{stripeSessionId}")
    public String reconcileStripePayment() {
      return "Reconciled";
    }
  }

  @Test
  void shouldReturn403WhenClientTriesToReconcileStripePayment() throws Exception {

    mockMvc
        .perform(
            post("/api/payments/admin/reconcile/cs_test_123").with(user("client").roles("CLIENT")))
        .andExpect(status().isForbidden());
  }

  @Test
  void shouldAllowAdminToReconcileStripePayment() throws Exception {

    mockMvc
        .perform(
            post("/api/payments/admin/reconcile/cs_test_123").with(user("admin").roles("ADMIN")))
        .andExpect(status().isOk())
        .andExpect(content().string("Reconciled"));
  }
  /*
  @Test
  void shouldRegisterReconcileEndpoint() {
    handlerMapping
        .getHandlerMethods()
        .forEach((mapping, method) -> {
          System.out.println(mapping + " -> " + method);
        });
  }*/
}
