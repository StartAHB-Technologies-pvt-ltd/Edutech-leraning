package com.edutech.learning.service.impl;

import com.edutech.learning.dto.CourseRequestDto;
import com.edutech.learning.model.Course;
import com.edutech.learning.client.UserClient;
import com.edutech.learning.repository.CourseRepository;
import com.edutech.learning.service.CourseService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserClient userClient;

    public CourseServiceImpl(CourseRepository courseRepository, UserClient userClient) {
        this.courseRepository = courseRepository;
        this.userClient = userClient;
    }

    @Override
    public Course createCourse(CourseRequestDto request, String instructorEmail) {
        UserClient.UserInfoResponse instructor = userClient.getUserByEmail(instructorEmail);
        if (instructor == null || instructor.id() == null
                || !("INSTRUCTOR".equalsIgnoreCase(instructor.role())
                || "ROLE_INSTRUCTOR".equalsIgnoreCase(instructor.role()))) {
            throw new AccessDeniedException("Only instructor accounts can create courses");
        }

        Course course = new Course();

        course.setInstructorId(instructor.id());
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