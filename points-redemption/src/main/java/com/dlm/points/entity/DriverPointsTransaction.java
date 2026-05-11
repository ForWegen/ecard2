package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_points_transaction")
public class DriverPointsTransaction {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String transactionNo;
    private Long driverId;
    private Integer transactionType;
    private Integer pointsSource;
    private String sourceId;
    private BigDecimal pointsChange;
    private BigDecimal beforePoints;
    private BigDecimal afterPoints;
    private LocalDateTime expireTime;
    private Long expireTimestamp;
    private LocalDate deliveryDate;
    private Integer totalDelivery;
    private Integer validDelivery;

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
