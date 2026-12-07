package com.lockerline.door;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The residents table. */
@Repository
public class ResidentRepository {

    private final JdbcClient jdbc;

    public ResidentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Whether a resident is registered at this flat in this tower. */
    public boolean exists(long towerId, String flat) {
        Integer count = jdbc.sql("SELECT COUNT(*) FROM residents WHERE tower_id = ? AND flat = ?")
                .params(towerId, flat)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }

    /** Seeds one resident flat if not already present. */
    public void insert(long towerId, String flat) {
        jdbc.sql("MERGE INTO residents (tower_id, flat) KEY (tower_id, flat) VALUES (?, ?)")
                .params(towerId, flat)
                .update();
    }
}