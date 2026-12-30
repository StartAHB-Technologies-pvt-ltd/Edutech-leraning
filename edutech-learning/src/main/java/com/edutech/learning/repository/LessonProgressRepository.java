package com.edutech.learning.repository;

import com.edutech.learning.model.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    List<LessonProgress> findByUserIdAndCourseIdAndCompletedTrue(Long userId, String courseId);
    Optional<LessonProgress> findByUserIdAndCourseIdAndLessonId(Long userId, String courseId, String lessonId);
    long countByUserIdAndCourseIdAndCompletedTrue(Long userId, String courseId);
}