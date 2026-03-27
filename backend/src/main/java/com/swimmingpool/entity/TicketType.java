package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_type")
public class TicketType extends BaseEntity {
    private String typeName;
    private BigDecimal price;
    private Integer durationDays;
    private Integer times;
    private String description;
    private Integer status;
}

