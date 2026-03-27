package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.Course;

public interface CourseService extends IService<Course> {
    Course createCourse(Course course);
    void updateCourseStatus(Long courseId, Integer status);
    Integer getEnrollmentCount(Long courseId);
}

