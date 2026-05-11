package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_points_redemption_order")
public class DriverPointsRedemptionOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private String transactionNo;
    private String ecardInventoryId;
    private Long driverId;
    private String driverName;
    private Long siteId;
    private String siteName;
    private Long fleetId;
    private String fleetName;
    private Integer flowStatus;
    private Integer orderStatus;
    private BigDecimal totalPoints;
    
    private LocalDateTime orderCreateTime;
    private Long orderCreateTimestamp;
    private LocalDateTime pointsDeductTime;
    private Long pointsDeductTimestamp;
    private LocalDateTime redeemCompleteTime;
    private Long redeemCompleteTimestamp;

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
