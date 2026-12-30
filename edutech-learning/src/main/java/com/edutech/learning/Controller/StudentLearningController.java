package com.edutech.learning.Controller;

import com.edutech.learning.model.Enrollment;
import com.edutech.learning.model.LessonProgress;
import com.edutech.learning.repository.EnrollmentRepository;
import com.edutech.learning.repository.LessonProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class StudentLearningController {

    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;

    // 1. My Courses screen API (All enrollments visible for testing)
    @GetMapping("/my-courses")
    public ResponseEntity<Map<String, Object>> getMyCourses(@AuthenticationPrincipal Jwt jwt) {
        List<Enrollment> enrollments = enrollmentRepository.findAllByOrderByLastAccessedAtDesc();

        List<Enrollment> active = enrollments.stream()
                .filter(e -> !"completed".equalsIgnoreCase(e.getStatus()))
                .toList();

        List<Enrollment> completed = enrollments.stream()
                .filter(e -> "completed".equalsIgnoreCase(e.getStatus()))
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        // Latest accessed active course -> Featured Card
        response.put("featuredCourse", active.isEmpty() ? null : mapEnrollment(active.get(0)));
        // Remaining active / not-started courses -> Other Courses Grid
        response.put("otherCourses", active.size() > 1
                ? active.subList(1, active.size()).stream().map(this::mapEnrollment).toList()
                : List.of());

        // Completed course -> Latest Milestone Card
        if (!completed.isEmpty()) {
            Enrollment m = completed.get(0);
            String formattedDate = m.getCompletedAt() != null
                    ? "Completed " + m.getCompletedAt().format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))
                    : "Completed";
            response.put("latestMilestone", Map.of(
                    "id", m.getCourseId(),
                    "title", m.getCourseTitle(),
                    "completedDate", formattedDate,
                    "certificateUrl", m.getCertificateUrl() != null ? m.getCertificateUrl() : ""
            ));
        } else {
            response.put("latestMilestone", null);
        }

        return ResponseEntity.ok(response);
    }

    // 2. Course Details / Completed lessons API
    @GetMapping("/courses/{courseId}")
    public ResponseEntity<Map<String, Object>> getCourseProgress(
            @PathVariable String courseId,
            @AuthenticationPrincipal Jwt jwt) {

        Enrollment enrollment = enrollmentRepository.findFirstByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found for course: " + courseId));

        List<String> completedLessonIds = lessonProgressRepository
                .findByUserIdAndCourseIdAndCompletedTrue(enrollment.getUserId(), courseId)
                .stream()
                .map(LessonProgress::getLessonId)
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("courseId", enrollment.getCourseId());
        response.put("courseTitle", enrollment.getCourseTitle());
        response.put("category", enrollment.getCategory());
        response.put("instructor", enrollment.getInstructorName());
        response.put("totalModules", enrollment.getTotalModules());
        response.put("totalLessons", enrollment.getTotalLessons());
        response.put("completedLessons", enrollment.getCompletedLessonsCount());
        response.put("progress", enrollment.getProgressPercent());
        response.put("totalDuration", enrollment.getDuration());
        response.put("completedLessonIds", completedLessonIds);

        return ResponseEntity.ok(response);
    }

    // 3. Mark Lesson Complete & Auto-recalculate Progress %
    @PostMapping("/lessons/{lessonId}/complete")
    public ResponseEntity<Map<String, Object>> completeLesson(
            @PathVariable String lessonId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal Jwt jwt) {

        String courseId = body.get("courseId");
        Enrollment enrollment = enrollmentRepository.findFirstByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        Long userId = enrollment.getUserId();

        LessonProgress progress = lessonProgressRepository
                .findByUserIdAndCourseIdAndLessonId(userId, courseId, lessonId)
                .orElse(LessonProgress.builder()
                        .userId(userId)
                        .courseId(courseId)
                        .lessonId(lessonId)
                        .build());

        progress.setCompleted(true);
        progress.setUpdatedAt(LocalDateTime.now());
        lessonProgressRepository.save(progress);

        long completedCount = lessonProgressRepository.countByUserIdAndCourseIdAndCompletedTrue(userId, courseId);

        int percent = enrollment.getTotalLessons() > 0
                ? (int) Math.round((completedCount * 100.0) / enrollment.getTotalLessons())
                : 0;

        enrollment.setCompletedLessonsCount((int) completedCount);
        enrollment.setProgressPercent(Math.min(percent, 100));
        enrollment.setLastAccessedAt(LocalDateTime.now());
        if (percent >= 100) {
            enrollment.setStatus("completed");
            enrollment.setCompletedAt(LocalDateTime.now());
        } else {
            enrollment.setStatus("in-progress");
        }
        enrollmentRepository.save(enrollment);

        return ResponseEntity.ok(Map.of(
                "lessonId", lessonId,
                "completed", true,
                "completedLessons", completedCount,
                "progress", enrollment.getProgressPercent()
        ));
    }

    private Map<String, Object> mapEnrollment(Enrollment e) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", e.getCourseId());
        map.put("title", e.getCourseTitle());
        map.put("shortTagline", e.getShortTagline());
        map.put("instructor", e.getInstructorName());
        map.put("completedLessons", e.getCompletedLessonsCount());
        map.put("totalLessons", e.getTotalLessons());
        map.put("progress", e.getProgressPercent());
        map.put("nextLesson", e.getNextLessonTitle() != null ? "Up next: " + e.getNextLessonTitle() : null);
        map.put("duration", e.getDuration());
        map.put("theme", e.getTheme());
        map.put("status", e.getStatus());
        return map;
    }
}