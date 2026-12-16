package com.distributoros.common.config;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

class DatabaseConnectionCheckTest {
  @Test
  void checksDatabaseVersion() {
    JdbcTemplate jdbc = mock(JdbcTemplate.class);
    when(jdbc.queryForObject("SELECT version()", String.class)).thenReturn("PostgreSQL");
    new DatabaseConnectionCheck(jdbc).run(null);
    verify(jdbc).queryForObject("SELECT version()", String.class);
  }

  @Test
  void propagatesDatabaseFailures() {
    JdbcTemplate jdbc = mock(JdbcTemplate.class);
    when(jdbc.queryForObject("SELECT version()", String.class))
        .thenThrow(new DataAccessResourceFailureException("unavailable"));
    assertThatThrownBy(() -> new DatabaseConnectionCheck(jdbc).run(null))
        .isInstanceOf(DataAccessResourceFailureException.class);
  }
}
