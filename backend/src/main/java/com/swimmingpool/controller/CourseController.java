package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.entity.Course;
import com.swimmingpool.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/course")
public class CourseController {
    
    @Autowired
    private CourseService courseService;

    @PostMapping
    public Result<Course> save(@RequestBody Course course) {
        Course result = courseService.createCourse(course);
        return Result.success(result);
    }

    @GetMapping("/page")
    public Result<PageResult<Course>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) Integer status) {
        Page<Course> page = new Page<>(current, size);
        QueryWrapper<Course> wrapper = new QueryWrapper<>();
        if (courseName != null && !courseName.isEmpty()) {
            wrapper.like("course_name", courseName);
        }
        if (coachId != null) {
            wrapper.eq("coach_id", coachId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Course> result = courseService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Course>> list(@RequestParam(required = false) Integer status) {
        QueryWrapper<Course> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("create_time");
        List<Course> list = courseService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        Course course = courseService.getById(id);
        if (course != null) {
            // 获取报名人数
            Integer enrollmentCount = courseService.getEnrollmentCount(id);
            course.setMaxStudents(enrollmentCount); // 临时使用maxStudents字段返回报名人数
        }
        return Result.success(course);
    }

    @PutMapping
    public Result<Course> update(@RequestBody Course course) {
        courseService.updateById(course);
        return Result.success(course);
    }

    @PutMapping("/status/{id}")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        courseService.updateCourseStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        courseService.removeById(id);
        return Result.success();
    }
}

