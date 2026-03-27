package com.swimmingpool.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swimmingpool.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member")
public class Member extends BaseEntity {
    private String memberNo;
    private String name;
    
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号必须是11位数字且以1开头")
    private String phone;
    private Integer gender; // 1-男，2-女
    private LocalDate birthday;
    private String idCard;
    private String address;
    private Integer memberLevel; // 1-普通，2-银卡，3-金卡，4-钻石
    private Integer points;
    private BigDecimal totalConsumption;
    private Integer status;
}

