package com.distributoros;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

import com.distributoros.identity.api.RegisterRequest;
import com.distributoros.identity.repository.BusinessMembershipRepository;
import com.distributoros.identity.service.DuplicateEmailException;
import com.distributoros.identity.service.RegistrationService;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@SpringBootTest
class RegistrationIT {
  @Container
  static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

  @DynamicPropertySource
  static void databaseProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired RegistrationService service;
  @Autowired JdbcTemplate jdbc;
  @Autowired PasswordEncoder encoder;
  @MockitoSpyBean BusinessMembershipRepository memberships;

  @AfterEach
  void resetMemberships() {
    reset(memberships);
  }

  @Test
  void persistsRegistrationAndRejectsDuplicate() {
    String email = UUID.randomUUID() + "@example.com";
    RegisterRequest request =
        new RegisterRequest("Business", "Owner", email.toUpperCase(), "password");
    var result = service.register(request);
    var row =
        jdbc.queryForMap(
            """
            SELECT u.email, u.password_hash, m.role, m.status
            FROM users u JOIN business_memberships m ON m.user_id = u.id
            WHERE u.id = ? AND m.business_id = ?
            """,
            result.userId(),
            result.businessId());
    assertThat(result.membershipId()).isNotNull();
    assertThat(row)
        .containsEntry("email", email)
        .containsEntry("role", "OWNER")
        .containsEntry("status", "ACTIVE");
    assertThat(encoder.matches("password", (String) row.get("password_hash"))).isTrue();
    assertThatThrownBy(() -> service.register(request)).isInstanceOf(DuplicateEmailException.class);
  }

  @Test
  void rollsBackBusinessAndUserIfMembershipCreationFails() {
    String email = UUID.randomUUID() + "@example.com";
    Integer before = jdbc.queryForObject("SELECT count(*) FROM businesses", Integer.class);
    doThrow(new DataIntegrityViolationException("membership failure"))
        .when(memberships)
        .save(any());
    assertThatThrownBy(
            () -> service.register(new RegisterRequest("Rollback", "Owner", email, "password")))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThat(jdbc.queryForObject("SELECT count(*) FROM businesses", Integer.class))
        .isEqualTo(before);
    assertThat(
            jdbc.queryForObject("SELECT count(*) FROM users WHERE email = ?", Integer.class, email))
        .isZero();
  }
}
