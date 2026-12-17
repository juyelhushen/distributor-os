package com.distributoros.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

  @Bean
  public OpenAPI distributorOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("DistributorOS API")
                .description(
                    "REST API for managing distributor businesses, identity, inventory, and sales.")
                .version("v1")
                .contact(
                    new Contact()
                        .name("DistributorOS Engineering")
                        .url("https://github.com/juyelhushen/distributor-os")));
  }
}
