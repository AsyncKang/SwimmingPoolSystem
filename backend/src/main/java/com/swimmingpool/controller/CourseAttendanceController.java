package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.entity.CourseAttendance;
import com.swimmingpool.service.CourseAttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/course-attendance")
public class CourseAttendanceController {
    
    @Autowired
    private CourseAttendanceService courseAttendanceService;

    @PostMapping("/sign-in")
    public Result<CourseAttendance> signIn(
            @RequestParam Long enrollmentId,
            @RequestParam Long memberId) {
        CourseAttendance attendance = courseAttendanceService.signIn(enrollmentId, memberId);
        return Result.success(attendance);
    }

    @PutMapping("/status/{id}")
    public Result<?> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String remark) {
        courseAttendanceService.updateAttendanceStatus(id, status, remark);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult<CourseAttendance>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long enrollmentId,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate attendanceDate) {
        Page<CourseAttendance> page = new Page<>(current, size);
        QueryWrapper<CourseAttendance> wrapper = new QueryWrapper<>();
        if (courseId != null) {
            wrapper.eq("course_id", courseId);
        }
        if (enrollmentId != null) {
            wrapper.eq("enrollment_id", enrollmentId);
        }
        if (memberId != null) {
            wrapper.eq("member_id", memberId);
        }
        if (attendanceDate != null) {
            wrapper.eq("attendance_date", attendanceDate);
        }
        wrapper.orderByDesc("attendance_date");
        Page<CourseAttendance> result = courseAttendanceService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/by-enrollment/{enrollmentId}")
    public Result<List<CourseAttendance>> getByEnrollment(@PathVariable Long enrollmentId) {
        QueryWrapper<CourseAttendance> wrapper = new QueryWrapper<>();
        wrapper.eq("enrollment_id", enrollmentId);
        wrapper.eq("deleted", 0);
        wrapper.orderByAsc("attendance_date");
        List<CourseAttendance> list = courseAttendanceService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/by-course/{courseId}")
    public Result<List<CourseAttendance>> getByCourse(@PathVariable Long courseId) {
        QueryWrapper<CourseAttendance> wrapper = new QueryWrapper<>();
        wrapper.eq("course_id", courseId);
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("attendance_date");
        List<CourseAttendance> list = courseAttendanceService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<CourseAttendance> getById(@PathVariable Long id) {
        CourseAttendance attendance = courseAttendanceService.getById(id);
        return Result.success(attendance);
    }
}

