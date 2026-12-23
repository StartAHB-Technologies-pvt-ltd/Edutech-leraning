package com.edutech.learning.Controller;

import com.edutech.learning.dto.CourseRequestDto;
import com.edutech.learning.model.Course;
import com.edutech.learning.service.CourseService;
import jakarta.validation.Valid;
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
            @Valid @RequestBody CourseRequestDto request) {

        Course createdCourse = courseService.createCourse(request);

        return new ResponseEntity<>(createdCourse, HttpStatus.CREATED);
    }
}