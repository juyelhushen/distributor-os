package com.distributoros.business.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BusinessTest {
  @Test
  void initializesStatusAndTimestamps() {
    Business business = new Business();
    assertThat(business.getStatus()).isEqualTo(BusinessStatus.ACTIVE);
    business.onCreate();
    assertThat(business.getCreatedAt()).isNotNull().isEqualTo(business.getUpdatedAt());
    business.onUpdate();
    assertThat(business.getUpdatedAt()).isAfterOrEqualTo(business.getCreatedAt());
  }
}
