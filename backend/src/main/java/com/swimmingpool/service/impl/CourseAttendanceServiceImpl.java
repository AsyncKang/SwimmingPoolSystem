package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.CourseAttendance;
import com.swimmingpool.entity.CourseEnrollment;
import com.swimmingpool.mapper.CourseAttendanceMapper;
import com.swimmingpool.service.CourseAttendanceService;
import com.swimmingpool.service.CourseEnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class CourseAttendanceServiceImpl extends ServiceImpl<CourseAttendanceMapper, CourseAttendance> implements CourseAttendanceService {
    
    @Autowired
    private CourseEnrollmentService courseEnrollmentService;
    
    @Override
    @Transactional
    public CourseAttendance signIn(Long enrollmentId, Long memberId) {
        // 检查报名记录
        CourseEnrollment enrollment = courseEnrollmentService.getById(enrollmentId);
        if (enrollment == null || enrollment.getStatus() != 1) {
            throw new RuntimeException("报名记录不存在或已退课");
        }
        
        if (!enrollment.getMemberId().equals(memberId)) {
            throw new RuntimeException("报名记录与会员不匹配");
        }
        
        // 检查今天是否已签到
        QueryWrapper<CourseAttendance> wrapper = new QueryWrapper<>();
        wrapper.eq("enrollment_id", enrollmentId);
        wrapper.eq("member_id", memberId);
        wrapper.eq("attendance_date", LocalDate.now());
        wrapper.eq("deleted", 0);
        CourseAttendance exist = this.getOne(wrapper);
        
        if (exist != null && exist.getStatus() == 1) {
            throw new RuntimeException("今日已签到");
        }
        
        if (exist != null) {
            // 更新签到记录
            exist.setStatus(1);
            exist.setAttendanceTime(LocalDateTime.now());
            this.updateById(exist);
            return exist;
        } else {
            // 创建签到记录
            CourseAttendance attendance = new CourseAttendance();
            attendance.setCourseId(enrollment.getCourseId());
            attendance.setEnrollmentId(enrollmentId);
            attendance.setMemberId(memberId);
            attendance.setAttendanceDate(LocalDate.now());
            attendance.setAttendanceTime(LocalDateTime.now());
            attendance.setStatus(1); // 已签到
            this.save(attendance);
            return attendance;
        }
    }
    
    @Override
    public void updateAttendanceStatus(Long attendanceId, Integer status, String remark) {
        CourseAttendance attendance = this.getById(attendanceId);
        if (attendance == null) {
            throw new RuntimeException("签到记录不存在");
        }
        attendance.setStatus(status);
        attendance.setRemark(remark);
        this.updateById(attendance);
    }
}

