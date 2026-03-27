package com.swimmingpool.vo;

import com.swimmingpool.entity.EntryRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EntryRecordVO extends EntryRecord {
    private String memberNo; // 会员编号
    private String cardNo; // 会员卡编号
    private String saleNo; // 销售单编号
}

