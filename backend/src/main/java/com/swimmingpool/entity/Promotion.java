package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("promotion")
public class Promotion extends BaseEntity {
    private String promotionName;
    private Long ticketTypeId;
    private Integer discountType; // 1-固定金额，2-百分比
    private BigDecimal discountValue;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
}

