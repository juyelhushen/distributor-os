package com.distributoros.identity.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class BusinessMembershipTest {
  @Test
  void initializesStatusAndTimestamps() {
    BusinessMembership membership = new BusinessMembership();
    assertThat(membership.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
    membership.onCreate();
    assertThat(membership.getCreatedAt()).isNotNull().isEqualTo(membership.getUpdatedAt());
    membership.onUpdate();
    assertThat(membership.getUpdatedAt()).isAfterOrEqualTo(membership.getCreatedAt());
  }

  @Test
  void rejectsMissingUser() {
    assertThatThrownBy(() -> BusinessMembership.create(null, null, null))
        .isInstanceOf(NullPointerException.class);
  }
}
