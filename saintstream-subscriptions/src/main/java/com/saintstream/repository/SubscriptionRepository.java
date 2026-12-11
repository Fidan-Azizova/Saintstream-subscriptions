package com.saintstream.repository;

import com.saintstream.dto.MySubscriptionDto;
import com.saintstream.dto.PlanSummaryDto;
import com.saintstream.dto.SubscriptionDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class SubscriptionRepository {

    private final JdbcTemplate jdbc;

    public SubscriptionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // "Aktiv" = status active/trial VƏ vaxtı bitməyib
    public Optional<MySubscriptionDto> findActive(int userId) {
        String sql = """
                SELECT s.id, s.billing_cycle, s.is_trial, s.status, s.started_at, s.expires_at,
                       p.id AS plan_id, p.name, p.description,
                       CASE WHEN s.billing_cycle = 'yearly'
                            THEN p.yearly_price ELSE p.monthly_price END AS price
                FROM user_subscriptions s
                JOIN pricing_plans p ON p.id = s.plan_id
                WHERE s.user_id = ? AND s.status IN ('active', 'trial') AND s.expires_at > ?
                """;
        return jdbc.query(sql, (rs, i) -> new MySubscriptionDto(
                rs.getInt("id"),
                rs.getString("billing_cycle"),
                rs.getBoolean("is_trial"),
                rs.getString("status"),
                rs.getTimestamp("started_at").toLocalDateTime(),
                rs.getTimestamp("expires_at").toLocalDateTime(),
                new PlanSummaryDto(rs.getInt("plan_id"), rs.getString("name"),
                        rs.getString("description"), rs.getBigDecimal("price"))
        ), userId, Timestamp.valueOf(LocalDateTime.now())).stream().findFirst();
    }

    public SubscriptionDto insert(int userId, int planId, String billingCycle, boolean isTrial,
                                  String status, LocalDateTime startedAt, LocalDateTime expiresAt) {
        String sql = """
                INSERT INTO user_subscriptions
                    (user_id, plan_id, billing_cycle, is_trial, status,
                     started_at, expires_at, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userId);
            ps.setInt(2, planId);
            ps.setString(3, billingCycle);
            ps.setBoolean(4, isTrial);
            ps.setString(5, status);
            ps.setTimestamp(6, Timestamp.valueOf(startedAt));
            ps.setTimestamp(7, Timestamp.valueOf(expiresAt));
            ps.setTimestamp(8, Timestamp.valueOf(startedAt));
            ps.setTimestamp(9, Timestamp.valueOf(startedAt));
            return ps;
        }, keyHolder);

        return new SubscriptionDto(keyHolder.getKey().intValue(), planId, billingCycle,
                isTrial, status, startedAt, expiresAt);
    }

    // Vaxtı bitmiş (və ya aktiv olmayan) köhnə qeydi history-yə köçürüb silir.
    // user_id UNIQUE olduğu üçün bu olmasa, istifadəçi yenidən abunə ola bilməz.
    public void archiveExpired(int userId) {
        LocalDateTime now = LocalDateTime.now();
        String condition = " WHERE user_id = ? AND (expires_at <= ? OR status IN ('expired', 'cancelled'))";
        jdbc.update("""
                INSERT INTO subscription_history
                    (user_id, plan_id, billing_cycle, is_trial, status, started_at, expired_at, created_at)
                SELECT user_id, plan_id, billing_cycle, is_trial,
                       CASE WHEN status = 'cancelled' THEN 'cancelled' ELSE 'expired' END,
                       started_at, expires_at, ?
                FROM user_subscriptions
                """ + condition, Timestamp.valueOf(now), userId, Timestamp.valueOf(now));
        jdbc.update("DELETE FROM user_subscriptions" + condition, userId, Timestamp.valueOf(now));
    }

    public void markCancelled(int subscriptionId) {
        jdbc.update("UPDATE user_subscriptions SET status = 'cancelled', updated_at = ? WHERE id = ?",
                Timestamp.valueOf(LocalDateTime.now()), subscriptionId);
    }

    public void copyToHistory(int subscriptionId) {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbc.update("""
                INSERT INTO subscription_history
                    (user_id, plan_id, billing_cycle, is_trial, status, started_at, expired_at, created_at)
                SELECT user_id, plan_id, billing_cycle, is_trial, status, started_at, ?, ?
                FROM user_subscriptions WHERE id = ?
                """, now, now, subscriptionId);
    }

    public void delete(int subscriptionId) {
        jdbc.update("DELETE FROM user_subscriptions WHERE id = ?", subscriptionId);
    }
}
