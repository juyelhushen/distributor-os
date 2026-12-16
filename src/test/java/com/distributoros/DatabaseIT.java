package com.distributoros;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@SpringBootTest
class DatabaseIT {
  @Container
  static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

  @DynamicPropertySource
  static void databaseProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired JdbcTemplate jdbc;

  @Test
  void migrationsEnforceBusinessStatusAndRequiredName() {
    UUID id = UUID.randomUUID();
    jdbc.update("INSERT INTO businesses (id, name) VALUES (?, ?)", id, "Example");
    assertThat(jdbc.queryForObject("SELECT status FROM businesses WHERE id = ?", String.class, id))
        .isEqualTo("ACTIVE");
    assertThatThrownBy(
            () ->
                jdbc.update(
                    "INSERT INTO businesses (id, name, status) VALUES (?, ?, ?)",
                    UUID.randomUUID(),
                    "Example",
                    "INVALID"))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThatThrownBy(
            () ->
                jdbc.update(
                    "INSERT INTO businesses (id, name) VALUES (?, ?)", UUID.randomUUID(), null))
        .isInstanceOf(DataIntegrityViolationException.class);
  }
}
