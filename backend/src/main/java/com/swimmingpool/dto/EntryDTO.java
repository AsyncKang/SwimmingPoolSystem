package com.swimmingpool.dto;

import lombok.Data;

@Data
public class EntryDTO {
    private Long memberId;
    private Long memberCardId;
    private Long ticketSaleId;
    private Integer entryType; // 1-会员卡，2-单次票
    private Integer deviceType; // 1-闸机，2-手持设备
    private String cardNo; // 会员卡号或票号
}

