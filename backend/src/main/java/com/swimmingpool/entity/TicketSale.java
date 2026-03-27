package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_sale")
public class TicketSale extends BaseEntity {
    private String saleNo;
    private Long memberId;
    private Long ticketTypeId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private Integer paymentMethod; // 1-现金，2-微信，3-支付宝，4-银行卡
    private Integer saleType; // 1-在线销售，2-窗口销售
    private Long promotionId;
    private Long operatorId;
    private String remark;
}

