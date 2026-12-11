package com.saintstream.repository;

import com.saintstream.dto.MySubscriptionDto;
import com.saintstream.dto.PlanSummaryDto;
import com.saintstream.dto.ProfileData;
import com.saintstream.dto.UserDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class ProfileRepository {

    private final JdbcTemplate jdbc;

    public ProfileRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Bir sorğu: users LEFT JOIN user_subscriptions LEFT JOIN pricing_plans
    public Optional<ProfileData> findProfile(int userId) {
        String sql = """
                SELECT u.id, u.username, u.email, u.created_at,
                       s.id AS sub_id, s.billing_cycle, s.is_trial, s.status,
                       s.started_at, s.expires_at,
                       p.id AS plan_id, p.name AS plan_name,
                       CASE WHEN s.billing_cycle = 'yearly'
                            THEN p.yearly_price ELSE p.monthly_price END AS price
                FROM users u
                LEFT JOIN user_subscriptions s
                       ON s.user_id = u.id
                      AND s.status IN ('active', 'trial')
                      AND s.expires_at > ?
                LEFT JOIN pricing_plans p ON p.id = s.plan_id
                WHERE u.id = ?
                """;
        return jdbc.query(sql, (rs, i) -> {
            UserDto user = new UserDto(rs.getInt("id"), rs.getString("username"),
                    rs.getString("email"), rs.getTimestamp("created_at").toLocalDateTime());

            MySubscriptionDto subscription = null;
            if (rs.getObject("sub_id") != null) {
                subscription = new MySubscriptionDto(
                        rs.getInt("sub_id"),
                        rs.getString("billing_cycle"),
                        rs.getBoolean("is_trial"),
                        rs.getString("status"),
                        rs.getTimestamp("started_at").toLocalDateTime(),
                        rs.getTimestamp("expires_at").toLocalDateTime(),
                        new PlanSummaryDto(rs.getInt("plan_id"), rs.getString("plan_name"),
                                null, rs.getBigDecimal("price")));
            }
            return new ProfileData(user, subscription);
        }, Timestamp.valueOf(LocalDateTime.now()), userId).stream().findFirst();
    }
}
