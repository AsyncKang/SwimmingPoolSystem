package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("business_statistics")
public class BusinessStatistics extends BaseEntity {
    private LocalDate statDate;
    private String statType; // daily-日统计，monthly-月统计，yearly-年统计
    private Integer ticketSalesCount;
    private BigDecimal ticketSalesAmount;
    private Integer entryCount;
    private Integer courseSalesCount;
    private BigDecimal courseSalesAmount;
    private Integer memberCount;
    private Integer newMemberCount;
}

