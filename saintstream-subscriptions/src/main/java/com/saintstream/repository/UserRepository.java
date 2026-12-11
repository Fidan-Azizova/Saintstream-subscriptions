package com.saintstream.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepository {

    // Login üçün lazım olan məlumat
    public record Credentials(int id, String passwordHash) {
    }

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Credentials> findCredentials(String email) {
        return jdbc.query("SELECT id, password_hash FROM users WHERE email = ?",
                (rs, i) -> new Credentials(rs.getInt("id"), rs.getString("password_hash")),
                email).stream().findFirst();
    }
}
