package org.dance.dsappbackend.repository;

import org.dance.dsappbackend.dto.MonthlyChargeStudentProjection;
import org.dance.dsappbackend.entity.Charge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ChargeRepository extends JpaRepository<Charge, Long> {

    @Query(value = """
        SELECT
            s.id AS studentId,
            g.id AS groupId,
            sp.id AS subscriptionPlanId,
            sp.price AS price
        FROM groups g
        JOIN student_groups sg ON sg.group_id = g.id
        JOIN students s ON s.id = sg.student_id
        JOIN users u ON u.id = s.user_id
        JOIN group_subscriptions gs ON gs.group_id = g.id
        JOIN subscription_plans sp ON sp.id = gs.subscription_plan_id
        WHERE sp.is_active = true
          AND sp.billing_mode = 'AUTO'
          AND g.is_active = true
          AND u.is_active = true
          AND NOT EXISTS (
              SELECT 1
              FROM charges c
              WHERE c.student_id = s.id
                AND c.group_id = g.id
                AND c.subscription_plan_id = sp.id
                AND c.period = :period
          )
        """, nativeQuery = true)
    List<MonthlyChargeStudentProjection> findAllMonthlyChargeStudents(@Param("period") LocalDate period);

}
