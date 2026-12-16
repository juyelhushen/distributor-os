package com.distributoros.identity.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class UserTest {
  @Test
  void initializesIdentityStatusAndTimestamps() {
    User user = User.create("Example", "  OWNER@Example.COM  ", "hash");
    assertThat(user.getEmail()).isEqualTo("owner@example.com");
    assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    user.onCreate();
    assertThat(user.getCreatedAt()).isNotNull().isEqualTo(user.getUpdatedAt());
    user.onUpdate();
    assertThat(user.getUpdatedAt()).isAfterOrEqualTo(user.getCreatedAt());
  }

  @Test
  void rejectsInvalidEmailAndKeepsPreviousValue() {
    User user = User.create("Example", "user@example.com", "hash");
    assertThatThrownBy(() -> user.setEmail("  ")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> user.setEmail("a b@example.com"))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> user.setEmail("K@example.com"))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> user.setEmail("a".repeat(151)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> user.setEmail(null)).isInstanceOf(NullPointerException.class);
    assertThat(user.getEmail()).isEqualTo("user@example.com");
  }

  @Test
  void hidesPasswordHashFromJackson() {
    String serialized =
        JsonMapper.builder()
            .findAndAddModules()
            .build()
            .writeValueAsString(User.create("Example", "user@example.com", "secret-hash"));
    assertThat(serialized)
        .contains("user@example.com")
        .doesNotContain("secret-hash", "passwordHash");
  }
}
