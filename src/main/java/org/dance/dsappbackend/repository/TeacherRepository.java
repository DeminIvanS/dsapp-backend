package org.dance.dsappbackend.repository;

import org.dance.dsappbackend.entity.SubscriptionPlan;
import org.dance.dsappbackend.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    List<Teacher> findAllByUserIsActive(Boolean isActive);
}
