package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_ecard_inventory_log")
public class DriverEcardInventoryLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long driverEcardInventoryId;
    private Integer type;
    private String content;

    private Long createBy;
    private String createByName;
    private Long updateBy;
    private String updateByName;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
