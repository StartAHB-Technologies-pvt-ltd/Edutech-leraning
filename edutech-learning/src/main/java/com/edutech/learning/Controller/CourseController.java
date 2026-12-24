package com.edutech.learning.Controller;

import com.edutech.learning.dto.CourseRequestDto;
import com.edutech.learning.model.Course;
import com.edutech.learning.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    public ResponseEntity<Course> createCourse(
            @Valid @RequestBody CourseRequestDto request,
            @AuthenticationPrincipal Jwt jwt) {

        String instructorEmail = jwt.getClaimAsString("email");
        if (instructorEmail == null || instructorEmail.isBlank()) {
            instructorEmail = jwt.getSubject();
        }
        if (instructorEmail == null || instructorEmail.isBlank()) {
            throw new AccessDeniedException("Authenticated token must identify the user by email");
        }

        Course createdCourse = courseService.createCourse(request, instructorEmail);

        return new ResponseEntity<>(createdCourse, HttpStatus.CREATED);
    }
}