package com.swimmingpool.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 票务销售视图对象
 */
@Data
public class TicketSaleVO {
    private Long id;
    private String saleNo;
    private Long memberId;
    private String memberNo; // 会员编号
    private String memberName; // 会员姓名
    private Long ticketTypeId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private Integer paymentMethod;
    private Integer saleType;
    private Long promotionId;
    private Long operatorId;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

