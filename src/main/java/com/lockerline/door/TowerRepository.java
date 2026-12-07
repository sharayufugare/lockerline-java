package com.lockerline.door;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The towers table. */
@Repository
public class TowerRepository {

    private final JdbcClient jdbc;

    public TowerRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Database id of a tower by its short code, if it exists. */
    public Optional<Long> idOf(String code) {
        return jdbc.sql("SELECT id FROM towers WHERE code = ?").param(code).query(Long.class).optional();
    }

    /** Seeds one tower and returns its database id. */
    public long insert(String code, String name) {
        jdbc.sql("INSERT INTO towers (code, name) VALUES (?, ?)").params(code, name).update();
        return idOf(code).orElseThrow();
    }
}