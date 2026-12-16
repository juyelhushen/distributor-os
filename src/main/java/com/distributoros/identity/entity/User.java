package com.distributoros.identity.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "users",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_users_email",
          columnNames = {"email"})
    })
@Getter
@Setter
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "full_name", nullable = false, length = 150)
  private String fullName;

  @Setter(lombok.AccessLevel.NONE)
  @Column(nullable = false, length = 150)
  private String email;

  @JsonIgnore
  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private UserStatus status = UserStatus.ACTIVE;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  @PrePersist
  void onCreate() {
    var now = OffsetDateTime.now();
    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = OffsetDateTime.now();
  }

  protected User() {}

  public static User create(String fullName, String email, String passwordHash) {
    User user = new User();
    user.fullName = Objects.requireNonNull(fullName, "fullName");
    user.setEmail(email);
    user.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
    return user;
  }

  public void setEmail(String email) {
    this.email = normalizeEmail(email);
  }

  public static String normalizeEmail(String email) {
    Objects.requireNonNull(email, "email");
    int start = 0;
    int end = email.length();
    while (start < end && email.charAt(start) == ' ') {
      start++;
    }
    while (end > start && email.charAt(end - 1) == ' ') {
      end--;
    }
    String trimmed = email.substring(start, end);
    if (trimmed.isEmpty()
        || trimmed.length() > 150
        || !trimmed.chars().allMatch(c -> c >= 33 && c <= 126)) {
      throw new IllegalArgumentException("Email must contain 1 to 150 printable ASCII characters");
    }
    return trimmed.toLowerCase(Locale.ROOT);
  }
}
