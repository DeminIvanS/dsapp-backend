package org.dance.dsappbackend.repository;

import org.dance.dsappbackend.entity.Student;
import org.dance.dsappbackend.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findAllByUserIsActive(Boolean isActive);
}
