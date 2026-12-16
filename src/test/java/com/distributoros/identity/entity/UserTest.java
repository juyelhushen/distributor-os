package com.distributoros.identity.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UserTest {
  @Test
  void initializesRoleStatusAndTimestamps() {
    User user = new User();
    assertThat(user.getRole()).isEqualTo(UserRole.EMPLOYEE);
    assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    user.onCreate();
    assertThat(user.getCreatedAt()).isNotNull().isEqualTo(user.getUpdatedAt());
    user.onUpdate();
    assertThat(user.getUpdatedAt()).isAfterOrEqualTo(user.getCreatedAt());
  }
}
