package com.distributoros;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
class IdentityMigrationIT {
  @Container
  static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

  @Test
  void migratesExistingUsersAndPreservesRelationshipsAndStatuses() {
    String schema = newSchema();
    flyway(schema, true).migrate();
    JdbcTemplate jdbc = jdbc(schema);
    UUID business = UUID.randomUUID();
    UUID user = UUID.randomUUID();
    OffsetDateTime timestamp = OffsetDateTime.parse("2024-01-02T03:04:05Z");
    jdbc.update("INSERT INTO businesses (id, name) VALUES (?, ?)", business, "Example");
    jdbc.update(
        """
        INSERT INTO users (id, business_id, full_name, email, password_hash, role, status, created_at, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """,
        user,
        business,
        "Person",
        " Owner@Example.COM ",
        "existing-hash",
        "ADMIN",
        "INACTIVE",
        timestamp,
        timestamp);

    flyway(schema, false).migrate();

    var migratedUser = jdbc.queryForMap("SELECT * FROM users WHERE id = ?", user);
    assertThat(migratedUser)
        .containsEntry("email", "owner@example.com")
        .containsEntry("password_hash", "existing-hash")
        .containsEntry("status", "INACTIVE");
    var membership = jdbc.queryForMap("SELECT * FROM business_memberships WHERE user_id = ?", user);
    assertThat(membership)
        .containsEntry("business_id", business)
        .containsEntry("role", "ADMIN")
        .containsEntry("status", "INACTIVE");
    OffsetDateTime migratedTimestamp =
        jdbc.queryForObject(
            "SELECT created_at FROM business_memberships WHERE user_id = ?",
            (result, row) -> result.getObject(1, OffsetDateTime.class),
            user);
    assertThat(migratedTimestamp).isNotNull();
    assertThat(migratedTimestamp.toInstant()).isEqualTo(timestamp.toInstant());
    assertThat(jdbc.queryForObject("SELECT count(*) FROM businesses", Integer.class)).isEqualTo(1);
    assertThat(jdbc.queryForObject("SELECT count(*) FROM users", Integer.class)).isEqualTo(1);
  }

  @Test
  void duplicateNormalizedEmailsFailWithoutLosingLegacyRows() {
    String schema = newSchema();
    flyway(schema, true).migrate();
    JdbcTemplate jdbc = jdbc(schema);
    UUID first = UUID.randomUUID();
    UUID second = UUID.randomUUID();
    jdbc.update("INSERT INTO businesses (id, name) VALUES (?, ?), (?, ?)", first, "A", second, "B");
    jdbc.update(
        "INSERT INTO users (id, business_id, full_name, email, password_hash) VALUES (?, ?, ?, ?, ?)",
        UUID.randomUUID(),
        first,
        "One",
        "Same@example.com",
        "hash");
    jdbc.update(
        "INSERT INTO users (id, business_id, full_name, email, password_hash) VALUES (?, ?, ?, ?, ?)",
        UUID.randomUUID(),
        second,
        "Two",
        " same@EXAMPLE.com ",
        "hash");

    assertThatThrownBy(() -> flyway(schema, false).migrate())
        .isInstanceOf(FlywayException.class)
        .hasStackTraceContaining("duplicate normalized user emails");
    assertThat(jdbc.queryForObject("SELECT count(*) FROM users", Integer.class)).isEqualTo(2);
    assertThat(jdbc.queryForObject("SELECT count(*) FROM businesses", Integer.class)).isEqualTo(2);
    assertThat(jdbc.queryForObject("SELECT count(business_id) FROM users", Integer.class))
        .isEqualTo(2);
  }

  private static String newSchema() {
    return "identity_" + UUID.randomUUID().toString().replace("-", "");
  }

  private static Flyway flyway(String schema, boolean v1Only) {
    var config =
        Flyway.configure()
            .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
            .schemas(schema)
            .defaultSchema(schema)
            .locations("classpath:db/migration");
    if (v1Only) {
      config.target("1");
    }
    return config.load();
  }

  private static JdbcTemplate jdbc(String schema) {
    String url = postgres.getJdbcUrl();
    String separator = url.contains("?") ? "&" : "?";
    return new JdbcTemplate(
        new DriverManagerDataSource(
            url + separator + "currentSchema=" + schema,
            postgres.getUsername(),
            postgres.getPassword()));
  }
}
