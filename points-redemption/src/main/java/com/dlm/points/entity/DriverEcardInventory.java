package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_ecard_inventory")
public class DriverEcardInventory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String cardNumber;
    private String cardPin;
    private BigDecimal amount;
    private String currency;
    private Integer type;
    private Integer status;
    private LocalDateTime distributeTime;
    private LocalDateTime receiveTime;

    private Long createBy;
    private String createByName;
    private Long updateBy;
    private String updateByName;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer delFlag;
}
