package com.distributoros.common.config;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.distributoros.common.api.ApiExceptionHandler;
import com.distributoros.identity.api.RegistrationController;
import com.distributoros.identity.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springdoc.webmvc.ui.SwaggerConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RegistrationController.class)
@Import({OpenApiConfiguration.class, ApiExceptionHandler.class})
@ImportAutoConfiguration({
  SpringDocConfiguration.class,
  SpringDocWebMvcConfiguration.class,
  SwaggerConfig.class
})
@EnableConfigurationProperties({
  SpringDocConfigProperties.class,
  SwaggerUiConfigProperties.class,
  SwaggerUiOAuthProperties.class
})
@ActiveProfiles("local")
class OpenApiDocumentationTest {
  @Autowired private MockMvc mockMvc;

  @MockitoBean private RegistrationService registrationService;

  @Test
  void publishesRegistrationSpecificationWithoutSensitiveFields() throws Exception {
    mockMvc
        .perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.info.title").value("DistributorOS API"))
        .andExpect(jsonPath("$.info.version").value("v1"))
        .andExpect(
            jsonPath("$.paths['/api/v1/auth/register'].post.summary")
                .value("Register a new business"))
        .andExpect(jsonPath("$.paths['/api/v1/auth/register'].post.tags[0]").value("Identity"))
        .andExpect(
            jsonPath(
                    "$.paths['/api/v1/auth/register'].post.requestBody.content['application/json'].schema.$ref")
                .value("#/components/schemas/RegisterRequest"))
        .andExpect(
            jsonPath("$.paths['/api/v1/auth/register'].post.responses['201'].description")
                .value("Business, owner account, and membership created"))
        .andExpect(
            jsonPath(
                    "$.paths['/api/v1/auth/register'].post.responses['201'].content['*/*'].schema.$ref")
                .value("#/components/schemas/RegisterResponse"))
        .andExpect(
            jsonPath("$.paths['/api/v1/auth/register'].post.responses['400'].description")
                .value("Required fields or registration values are invalid"))
        .andExpect(
            jsonPath("$.paths['/api/v1/auth/register'].post.responses['409'].description")
                .value("An account with the normalized email already exists"))
        .andExpect(
            jsonPath("$.components.schemas.RegisterRequest.properties.password.writeOnly")
                .value(true))
        .andExpect(
            jsonPath("$.components.schemas.RegisterRequest.properties.password.example")
                .doesNotExist())
        .andExpect(
            jsonPath("$.components.schemas.RegisterRequest.properties.email.example")
                .value("jordan@example.com"))
        .andExpect(jsonPath("$.components.schemas.RegisterResponse.properties.businessId").exists())
        .andExpect(
            jsonPath("$.components.schemas.RegisterResponse.properties.businessId.example")
                .value("550e8400-e29b-41d4-a716-446655440001"))
        .andExpect(
            jsonPath("$.components.schemas.RegisterResponse.properties.passwordHash")
                .doesNotExist())
        .andExpect(content().string(not(containsString("passwordHash"))));
  }

  @Test
  void servesSwaggerUiAtConfiguredPath() throws Exception {
    mockMvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
    mockMvc
        .perform(get("/swagger-ui/index.html"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith("text/html"));
  }
}
