package com.example.intelligentexaminationsystem.repository.course;

import com.example.intelligentexaminationsystem.domain.course.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
