package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course_attendance")
public class CourseAttendance extends BaseEntity {
    private Long courseId;
    private Long enrollmentId;
    private Long memberId;
    private LocalDate attendanceDate;
    private LocalDateTime attendanceTime;
    private Integer status; // 0-未签到，1-已签到，2-请假，3-缺勤
    private String remark;
}

