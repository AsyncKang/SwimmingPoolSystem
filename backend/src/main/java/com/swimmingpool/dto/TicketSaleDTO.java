package com.swimmingpool.dto;

import lombok.Data;

@Data
public class TicketSaleDTO {
    private Long memberId;
    private Long ticketTypeId;
    private Integer quantity;
    private Long promotionId;
    private Integer paymentMethod; // 1-现金，2-微信，3-支付宝，4-银行卡
    private Integer saleType; // 1-在线销售，2-窗口销售
    private Long operatorId;
    private String remark;
}

