package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.CourseAttendance;

public interface CourseAttendanceService extends IService<CourseAttendance> {
    CourseAttendance signIn(Long enrollmentId, Long memberId);
    void updateAttendanceStatus(Long attendanceId, Integer status, String remark);
}

