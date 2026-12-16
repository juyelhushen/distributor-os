package com.distributoros;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.distributoros.business.repository.BusinessRepository;
import com.distributoros.identity.entity.BusinessMembership;
import com.distributoros.identity.entity.BusinessMembershipRole;
import com.distributoros.identity.entity.User;
import com.distributoros.identity.repository.BusinessMembershipRepository;
import com.distributoros.identity.repository.UserRepository;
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
  @Autowired UserRepository users;
  @Autowired BusinessRepository businesses;
  @Autowired BusinessMembershipRepository memberships;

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

  @Test
  void persistsGlobalUserWithDifferentRolesAcrossBusinesses() {
    UUID first = UUID.randomUUID();
    UUID second = UUID.randomUUID();
    jdbc.update("INSERT INTO businesses (id, name) VALUES (?, ?)", first, "First");
    jdbc.update("INSERT INTO businesses (id, name) VALUES (?, ?)", second, "Second");
    User user = users.saveAndFlush(User.create("Person", " Test@Example.COM ", "hash"));
    memberships.saveAndFlush(
        BusinessMembership.create(
            user, businesses.getReferenceById(first), BusinessMembershipRole.OWNER));
    memberships.saveAndFlush(
        BusinessMembership.create(
            user, businesses.getReferenceById(second), BusinessMembershipRole.EMPLOYEE));

    assertThat(users.findByNormalizedEmail(" Test@Example.COM "))
        .get()
        .extracting(User::getId)
        .isEqualTo(user.getId());
    assertThat(memberships.findByUserIdAndBusinessId(user.getId(), first))
        .get()
        .extracting(BusinessMembership::getRole)
        .isEqualTo(BusinessMembershipRole.OWNER);
    assertThat(memberships.findByUserIdAndBusinessId(user.getId(), second))
        .get()
        .extracting(BusinessMembership::getRole)
        .isEqualTo(BusinessMembershipRole.EMPLOYEE);
    assertThatThrownBy(
            () ->
                memberships.saveAndFlush(
                    BusinessMembership.create(
                        user, businesses.getReferenceById(first), BusinessMembershipRole.ADMIN)))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void databaseRejectsDuplicateAndNonNormalizedEmails() {
    jdbc.update(
        "INSERT INTO users (id, full_name, email, password_hash) VALUES (?, ?, ?, ?)",
        UUID.randomUUID(),
        "First",
        "global@example.com",
        "hash");
    assertThatThrownBy(
            () ->
                jdbc.update(
                    "INSERT INTO users (id, full_name, email, password_hash) VALUES (?, ?, ?, ?)",
                    UUID.randomUUID(),
                    "Second",
                    "global@example.com",
                    "hash"))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThatThrownBy(
            () ->
                jdbc.update(
                    "INSERT INTO users (id, full_name, email, password_hash) VALUES (?, ?, ?, ?)",
                    UUID.randomUUID(),
                    "Second",
                    " Global@example.com ",
                    "hash"))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void databaseRejectsInvalidMembershipRoleStatusAndReferences() {
    UUID business = UUID.randomUUID();
    UUID user = UUID.randomUUID();
    jdbc.update("INSERT INTO businesses (id, name) VALUES (?, ?)", business, "Example");
    jdbc.update(
        "INSERT INTO users (id, full_name, email, password_hash) VALUES (?, ?, ?, ?)",
        user,
        "Example",
        "membership@example.com",
        "hash");
    String sql =
        "INSERT INTO business_memberships (id, user_id, business_id, role, status)"
            + " VALUES (?, ?, ?, ?, ?)";
    assertThatThrownBy(
            () -> jdbc.update(sql, UUID.randomUUID(), user, business, "INVALID", "ACTIVE"))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThatThrownBy(
            () -> jdbc.update(sql, UUID.randomUUID(), user, business, "OWNER", "INVALID"))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThatThrownBy(
            () ->
                jdbc.update(sql, UUID.randomUUID(), UUID.randomUUID(), business, "OWNER", "ACTIVE"))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThatThrownBy(
            () -> jdbc.update(sql, UUID.randomUUID(), user, UUID.randomUUID(), "OWNER", "ACTIVE"))
        .isInstanceOf(DataIntegrityViolationException.class);
  }
}
