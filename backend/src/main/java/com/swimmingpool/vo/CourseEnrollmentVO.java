package com.swimmingpool.vo;

import com.swimmingpool.entity.CourseEnrollment;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CourseEnrollmentVO extends CourseEnrollment {
    private String memberNo; // 会员编号
    private String memberName; // 会员姓名
}

