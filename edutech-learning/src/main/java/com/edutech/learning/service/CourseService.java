package com.edutech.learning.service;

import com.edutech.learning.dto.CourseRequestDto;
import com.edutech.learning.model.Course;

public interface CourseService {

    Course createCourse(CourseRequestDto request, String instructorEmail);
}