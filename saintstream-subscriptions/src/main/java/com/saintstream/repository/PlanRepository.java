package com.saintstream.repository;

import com.saintstream.dto.FeatureDto;
import com.saintstream.dto.PlanDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class PlanRepository {

    private final JdbcTemplate jdbc;

    public PlanRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<PlanDto> findAllWithFeatures(String billingCycle) {
        String sql = """
                SELECT p.id, p.name, p.description, p.is_popular,
                       CASE WHEN ? = 'yearly' THEN p.yearly_price ELSE p.monthly_price END AS price,
                       f.feature_name, f.feature_value, f.order_number
                FROM pricing_plans p
                LEFT JOIN plan_features f ON f.plan_id = p.id
                ORDER BY p.id, f.order_number
                """;

        // JOIN hər feature üçün bir sətir qaytarır, onları plana görə qruplaşdırırıq
        Map<Integer, PlanDto> plans = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            int planId = rs.getInt("id");
            PlanDto plan = plans.get(planId);
            if (plan == null) {
                plan = new PlanDto(planId, rs.getString("name"), rs.getString("description"),
                        rs.getBigDecimal("price"), rs.getBoolean("is_popular"),
                        billingCycle, new ArrayList<>());
                plans.put(planId, plan);
            }
            String featureName = rs.getString("feature_name");
            if (featureName != null) {
                // "Price" sətri seçilmiş billing cycle-a uyğun olsun
                String value = featureName.equals("Price")
                        ? "$" + plan.price() + (billingCycle.equals("yearly") ? "/year" : "/month")
                        : rs.getString("feature_value");
                plan.features().add(new FeatureDto(featureName, value, rs.getInt("order_number")));
            }
        }, billingCycle);

        return new ArrayList<>(plans.values());
    }

    public boolean existsById(int planId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM pricing_plans WHERE id = ?", Integer.class, planId);
        return count != null && count > 0;
    }
}
