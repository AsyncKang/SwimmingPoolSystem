package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coach")
public class Coach extends BaseEntity {
    private String name;
    private String phone;
    private Integer gender; // 1-男，2-女
    private String level;
    private String specialty;
    private String introduction;
    private Integer status;
}

