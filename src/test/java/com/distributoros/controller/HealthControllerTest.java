package com.distributoros.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HealthControllerTest {
  @Test
  void returnsApplicationHealth() {
    assertThat(new HealthController().health())
        .containsEntry("application", "DistributorOS")
        .containsEntry("status", "UP")
        .hasSize(2);
  }
}
