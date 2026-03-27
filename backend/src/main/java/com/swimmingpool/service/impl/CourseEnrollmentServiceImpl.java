package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.Course;
import com.swimmingpool.entity.CourseEnrollment;
import com.swimmingpool.entity.Member;
import com.swimmingpool.mapper.CourseEnrollmentMapper;
import com.swimmingpool.service.CourseEnrollmentService;
import com.swimmingpool.service.CourseService;
import com.swimmingpool.service.MemberService;
import com.swimmingpool.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class CourseEnrollmentServiceImpl extends ServiceImpl<CourseEnrollmentMapper, CourseEnrollment> implements CourseEnrollmentService {
    
    @Autowired
    @Lazy
    private CourseService courseService;
    
    @Autowired
    private MemberService memberService;
    
    @Override
    @Transactional
    public CourseEnrollment enroll(Long courseId, Long memberId, Integer paymentMethod) {
        // 检查课程是否存在
        Course course = courseService.getById(courseId);
        if (course == null || course.getStatus() != 1) {
            throw new BusinessException("课程不存在或不在报名中");
        }
        
        // 检查是否已报名
        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("course_id", courseId);
        wrapper.eq("member_id", memberId);
        wrapper.eq("status", 1);
        wrapper.eq("deleted", 0);
        CourseEnrollment exist = this.getOne(wrapper);
        if (exist != null) {
            throw new BusinessException("您已报名该课程");
        }
        
        // 检查报名人数
        Integer enrollmentCount = courseService.getEnrollmentCount(courseId);
        if (course.getMaxStudents() != null && enrollmentCount >= course.getMaxStudents()) {
            throw new BusinessException("课程报名人数已满");
        }
        
        // 创建报名记录
        CourseEnrollment enrollment = new CourseEnrollment();
        enrollment.setCourseId(courseId);
        enrollment.setMemberId(memberId);
        enrollment.setEnrollmentTime(LocalDateTime.now());
        enrollment.setPaymentAmount(course.getPrice());
        enrollment.setPaymentMethod(paymentMethod);
        enrollment.setStatus(1); // 已报名
        this.save(enrollment);
        
        // 更新会员积分和累计消费
        if (memberId != null && course.getPrice() != null) {
            Member member = memberService.getById(memberId);
            if (member != null) {
                // 计算积分：每消费1元获得1积分
                int pointsEarned = course.getPrice().intValue();
                int currentPoints = member.getPoints() != null ? member.getPoints() : 0;
                member.setPoints(currentPoints + pointsEarned);
                
                // 更新累计消费
                BigDecimal currentConsumption = member.getTotalConsumption() != null ? member.getTotalConsumption() : BigDecimal.ZERO;
                member.setTotalConsumption(currentConsumption.add(course.getPrice()));
                
                memberService.updateById(member);
            }
        }
        
        return enrollment;
    }
    
    @Override
    @Transactional
    public void cancelEnrollment(Long enrollmentId) {
        CourseEnrollment enrollment = this.getById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException("报名记录不存在");
        }
        enrollment.setStatus(0); // 已退课
        this.updateById(enrollment);
        
        // 退课时不扣减积分和累计消费（已消费的积分和金额保持不变）
    }
}

