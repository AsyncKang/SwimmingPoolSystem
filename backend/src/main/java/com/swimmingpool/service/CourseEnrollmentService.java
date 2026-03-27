package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.CourseEnrollment;

public interface CourseEnrollmentService extends IService<CourseEnrollment> {
    CourseEnrollment enroll(Long courseId, Long memberId, Integer paymentMethod);
    void cancelEnrollment(Long enrollmentId);
}

