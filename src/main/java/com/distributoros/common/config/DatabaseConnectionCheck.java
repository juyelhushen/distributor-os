package com.distributoros.common.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConnectionCheck implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseConnectionCheck(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {

        String version = jdbcTemplate.queryForObject(
                "SELECT version()",
                String.class
        );

        System.out.println("=================================");
        System.out.println("DistributorOS Database Connected!");
        System.out.println("PostgreSQL: " + version);
        System.out.println("=================================");
    }
}