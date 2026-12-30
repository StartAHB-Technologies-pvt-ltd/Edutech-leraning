package com.edutech.learning.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "enrollments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String courseId;

    private String courseTitle;
    private String shortTagline;
    private String instructorName;
    private String category;
    private String theme; // "lavender", "mint", "blue"

    private int totalModules;
    private int totalLessons;
    private int completedLessonsCount;
    private int progressPercent;

    private String duration;       // e.g. "14 lessons | 3h 20m"
    private String nextLessonTitle;
    private String status;         // "in-progress", "not-started", "completed"

    private String certificateUrl;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime completedAt;
}