package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_points_redemption_order_item")
public class DriverPointsRedemptionOrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private String goodsNo;
    private String goodsName;
    private String goodsNameEn;
    private String goodsNameEs;
    private Integer goodsType;
    private Integer ecardType;
    private BigDecimal ecardFaceValue;
    private Integer quantity;
    private BigDecimal pointsPerUnit;
    private BigDecimal subtotalPoints;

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
