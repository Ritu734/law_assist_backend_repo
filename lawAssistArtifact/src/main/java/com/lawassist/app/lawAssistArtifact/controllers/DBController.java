package com.lawassist.app.lawAssistArtifact.controllers;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DBController {

    private final JdbcTemplate jdbcTemplate;


    public DBController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @GetMapping("/db-test")
    public String testDb() {
        return jdbcTemplate.queryForObject("SELECT version()", String.class);
    }
}
