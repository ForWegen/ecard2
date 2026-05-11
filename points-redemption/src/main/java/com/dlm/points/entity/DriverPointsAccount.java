package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_points_account")
public class DriverPointsAccount {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long driverId;
    private Integer totalPoints;
    private Integer freezePoints;
    private LocalDateTime lastChangeTime;
    private Long lastChangeTimestamp;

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
