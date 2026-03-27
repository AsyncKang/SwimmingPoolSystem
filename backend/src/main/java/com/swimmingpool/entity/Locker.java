package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("locker")
public class Locker extends BaseEntity {
    private String lockerNo;
    private String area;
    private Integer status; // 0-空闲，1-使用中，2-故障
    private Integer openMethod; // 1-手环，2-二维码
    private String bindCode;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}

