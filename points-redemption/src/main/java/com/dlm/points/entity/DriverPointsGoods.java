package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_points_goods")
public class DriverPointsGoods {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String goodsNo;
    private String goodsName;
    private String goodsNameEn;
    private String goodsNameEs;
    private Integer goodsStatus;
    private Integer goodsType;
    private Integer pointsPrice;
    private Integer ecardType;
    private BigDecimal ecardFaceValue;
    private String goodsDetail;
    private String goodsDetailEn;
    private String goodsDetailEs;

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
