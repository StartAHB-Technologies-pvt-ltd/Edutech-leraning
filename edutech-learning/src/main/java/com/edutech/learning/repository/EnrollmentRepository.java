package com.edutech.learning.repository;

import com.edutech.learning.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findAllByOrderByLastAccessedAtDesc();
    List<Enrollment> findByUserIdOrderByLastAccessedAtDesc(Long userId);
    Optional<Enrollment> findByUserIdAndCourseId(Long userId, String courseId);
    Optional<Enrollment> findFirstByCourseId(String courseId);
}