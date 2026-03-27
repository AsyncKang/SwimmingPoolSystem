package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course")
public class Course extends BaseEntity {
    private String courseName;
    private Long coachId;
    private String courseType;
    private Integer totalHours;
    private BigDecimal price;
    private Integer maxStudents;
    private LocalDate startDate;
    private LocalDate endDate;
    private String scheduleTime;
    private String description;
    private Integer status; // 1-报名中，2-进行中，3-已结课，0-已取消
}

