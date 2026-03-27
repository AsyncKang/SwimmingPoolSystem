package com.swimmingpool.dto;

import lombok.Data;

@Data
public class LockerUseDTO {
    private Long lockerId; // 储物柜ID
    private String area; // 区域（可选，用于查找空闲储物柜）
    private Integer openMethod; // 开锁方式：1-手环，2-二维码
    private String bindCode; // 绑定码（手环号或二维码）
}

