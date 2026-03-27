package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member_card")
public class MemberCard extends BaseEntity {
    private Long memberId;
    private Long ticketTypeId;
    private String cardNo;
    private Integer totalTimes;
    private Integer remainingTimes;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status; // 1-有效，2-已用完，3-已过期，0-已退卡
    private BigDecimal purchasePrice;
    private LocalDateTime purchaseTime;
}

