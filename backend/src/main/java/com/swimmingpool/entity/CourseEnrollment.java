package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course_enrollment")
public class CourseEnrollment extends BaseEntity {
    private Long courseId;
    private Long memberId;
    private LocalDateTime enrollmentTime;
    private BigDecimal paymentAmount;
    private Integer paymentMethod; // 1-现金，2-微信，3-支付宝，4-银行卡
    private Integer status; // 1-已报名，2-已完成，0-已退课
}

