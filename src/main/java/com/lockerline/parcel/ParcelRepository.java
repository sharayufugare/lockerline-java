package com.lockerline.parcel;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.lockerline.door.SizeClass;

@Repository
public class ParcelRepository {

    public record Row(
            long id,
            String towerCode,
            String doorNo,
            SizeClass sizeClass,
            String flat,
            String state,
            Instant droppedAt) {}

    private final JdbcClient jdbc;

    public ParcelRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Insert a holding parcel in this door, with its code's hash and expiry; its database id. */
    public long insert(long towerId, String flat, SizeClass sizeClass, long doorId, Instant droppedAt,
                       String codeHash, Instant codeExpiresAt) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO parcels (tower_id, flat, size_class, door_id, dropped_at, state, code_hash, "
                        + "code_expires_at) VALUES (?, ?, ?, ?, ?, 'holding', ?, ?)")
                .params(towerId, flat, sizeClass.name(), doorId, Timestamp.from(droppedAt), codeHash, codeExpiresAt)
                .update(keys, "id");
        Number key = keys.getKey();
        if (key == null) {
            throw new IllegalStateException("Parcel insert returned no generated key");
        }
        return key.longValue();
    }

    /** Whether a parcel already holds this code hash, unused (a new code must differ). */
    public boolean codeInUse(String codeHash) {
        return jdbc.sql("SELECT count(*) FROM parcels WHERE code_hash = ? AND code_used_at IS NULL").param(codeHash)
                .query(Long.class).single() > 0;
    }

    public Optional<Row> findById(long id) {
        return jdbc.sql("""
                SELECT p.id, t.code AS tower_code, d.no AS door_no, p.size_class, p.flat, p.state, p.dropped_at
                FROM parcels p
                JOIN doors d ON d.id = p.door_id
                JOIN towers t ON t.id = p.tower_id
                WHERE p.id = ?
                """)
                .param(id)
                .query(Row.class)
                .optional();
    }
}