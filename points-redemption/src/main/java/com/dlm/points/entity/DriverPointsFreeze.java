package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_points_freeze")
public class DriverPointsFreeze {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long driverId;
    private Integer freezeType;
    private BigDecimal startPoints;
    private BigDecimal points;
    private BigDecimal endPoints;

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
