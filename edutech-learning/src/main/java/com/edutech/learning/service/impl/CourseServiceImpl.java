package com.edutech.learning.service.impl;

import com.edutech.learning.dto.CourseRequestDto;
import com.edutech.learning.model.Course;
import com.edutech.learning.repository.CourseRepository;
import com.edutech.learning.service.CourseService;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public Course createCourse(CourseRequestDto request) {

        Course course = new Course();


        course.setCategoryId(request.getCategoryId());
        course.setTitle(request.getTitle());
        course.setSubtitle(request.getSubtitle());
        course.setDescription(request.getDescription());
        course.setLevel(request.getLevel());
        course.setThumbnailUrl(request.getThumbnailUrl());

        course.setStatus("DRAFT");

        return courseRepository.save(course);
    }
}