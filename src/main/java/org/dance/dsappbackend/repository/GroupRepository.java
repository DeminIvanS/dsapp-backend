package org.dance.dsappbackend.repository;

import org.dance.dsappbackend.entity.Group;
import org.dance.dsappbackend.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    List<Group> findAllByIsActive(boolean isActive);

    boolean existsByTeacherIdAndIsActiveTrue(Long teacherId);

}
