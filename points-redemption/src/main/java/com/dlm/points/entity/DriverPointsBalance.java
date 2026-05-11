package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_points_balance")
public class DriverPointsBalance {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long driverId;
    private String transactionNo;
    private String sourceId;
    private BigDecimal totalPoints;
    private BigDecimal usedPoints;
    private BigDecimal remainPoints;
    private LocalDateTime expireTime;
    private Long expireTimestamp;
    private Integer status;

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
