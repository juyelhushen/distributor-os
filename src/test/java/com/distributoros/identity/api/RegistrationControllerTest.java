package com.distributoros.identity.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.distributoros.common.api.ApiExceptionHandler;
import com.distributoros.identity.service.DuplicateEmailException;
import com.distributoros.identity.service.RegistrationService;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class RegistrationControllerTest {
  private RegistrationService service;
  private MockMvc mvc;
  private LocalValidatorFactoryBean validator;

  @BeforeEach
  void setUp() {
    service = mock(RegistrationService.class);
    validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();
    mvc =
        MockMvcBuilders.standaloneSetup(new RegistrationController(service))
            .setControllerAdvice(new ApiExceptionHandler())
            .setValidator(validator)
            .build();
  }

  @AfterEach
  void closeValidator() {
    validator.close();
  }

  @Test
  void returnsCreatedWithoutSecrets() throws Exception {
    UUID business = UUID.randomUUID();
    UUID user = UUID.randomUUID();
    UUID membership = UUID.randomUUID();
    when(service.register(any())).thenReturn(new RegisterResponse(business, user, membership));
    mvc.perform(
            post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(valid()))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.businessId").value(business.toString()))
        .andExpect(jsonPath("$.userId").value(user.toString()))
        .andExpect(jsonPath("$.membershipId").value(membership.toString()))
        .andExpect(jsonPath("$.password").doesNotExist())
        .andExpect(jsonPath("$.passwordHash").doesNotExist());
  }

  @Test
  void returnsConflictForDuplicateEmail() throws Exception {
    when(service.register(any())).thenThrow(new DuplicateEmailException());
    mvc.perform(
            post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(valid()))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.detail").value("An account with this email already exists"));
  }

  @Test
  void acceptsPasswordAtBcryptByteLimit() throws Exception {
    when(service.register(any()))
        .thenReturn(new RegisterResponse(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()));
    String body =
        "{\"businessName\":\"Business\",\"ownerName\":\"Owner\",\"email\":\"a@example.com\",\"password\":\""
            + "é".repeat(36)
            + "\"}";
    mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isCreated());
  }

  @Test
  void rejectsInvalidInputWithoutCallingService() throws Exception {
    String[] bodies = {
      "{}",
      "{\"businessName\":\" \",\"ownerName\":\"Owner\",\"email\":\"a@example.com\",\"password\":\"password\"}",
      "{\"businessName\":\"Business\",\"ownerName\":\"Owner\",\"email\":\"bad\",\"password\":\"password\"}",
      "{\"businessName\":\"Business\",\"ownerName\":\"Owner\",\"email\":\"a@example.com\",\"password\":\"short\"}",
      "{\"businessName\":\"Business\",\"ownerName\":\"Owner\",\"email\":\"a@example.com\",\"password\":\""
          + "é".repeat(37)
          + "\"}",
      "{\"businessName\":\""
          + "a".repeat(151)
          + "\",\"ownerName\":\"Owner\",\"email\":\"a@example.com\",\"password\":\"password\"}"
    };
    for (String body : bodies) {
      mvc.perform(
              post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
          .andExpect(status().isBadRequest())
          .andExpect(
              content()
                  .string(
                      org.hamcrest.Matchers.not(
                          org.hamcrest.Matchers.containsString("passwordHash"))));
    }
    verifyNoInteractions(service);
  }

  private String valid() {
    return """
        {"businessName":"Business","ownerName":"Owner","email":"a@example.com","password":"password"}
        """;
  }
}
