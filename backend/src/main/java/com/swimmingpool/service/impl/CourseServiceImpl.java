package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.Course;
import com.swimmingpool.entity.CourseEnrollment;
import com.swimmingpool.mapper.CourseMapper;
import com.swimmingpool.service.CourseEnrollmentService;
import com.swimmingpool.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {
    
    @Autowired
    @Lazy
    private CourseEnrollmentService courseEnrollmentService;
    
    @Override
    public Course createCourse(Course course) {
        // 验证教练是否存在
        // 这里可以添加教练验证逻辑
        this.save(course);
        return course;
    }
    
    @Override
    public void updateCourseStatus(Long courseId, Integer status) {
        Course course = this.getById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        course.setStatus(status);
        this.updateById(course);
    }
    
    @Override
    public Integer getEnrollmentCount(Long courseId) {
        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("course_id", courseId);
        wrapper.eq("status", 1); // 已报名
        wrapper.eq("deleted", 0);
        return (int) courseEnrollmentService.count(wrapper);
    }
}

