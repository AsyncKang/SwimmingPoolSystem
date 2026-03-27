package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("entry_record")
public class EntryRecord extends BaseEntity {
    private Long memberId;
    private Long memberCardId;
    private Long ticketSaleId;
    private Integer entryType; // 1-会员卡，2-单次票
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Integer deviceType; // 1-闸机，2-手持设备
    private Integer status; // 1-已入场，2-已出场
}

