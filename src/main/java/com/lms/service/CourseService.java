package com.lms.service;

import com.lms.dto.CourseRequest;
import com.lms.entity.Course;
import com.lms.repository.CourseRepository;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;



@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    // CREATE
    public Course createCourse(CourseRequest request) {

        Course course = new Course();

        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setDuration(request.getDuration());
        course.setFees(request.getFees());

        return courseRepository.save(course);
    }

    // GET ALL
    public Page<Course> getAllCourses(Pageable pageable) {

        return courseRepository.findAll(pageable);

    }

    // GET BY ID
    public Course getCourseById(Long id) {

        return courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with id: " + id
                        )
                );
    }

    // UPDATE
    public Course updateCourse(
            Long id,
            CourseRequest request) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with id: " + id
                        )
                );

        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setDuration(request.getDuration());
        course.setFees(request.getFees());

        return courseRepository.save(course);
    }

    // DELETE
    public void deleteCourse(Long id) {

        if (!courseRepository.existsById(id)) {

            throw new RuntimeException(
                    "Course not found with id: " + id
            );
        }

        courseRepository.deleteById(id);
    }
}