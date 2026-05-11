package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dlm_driver_ecard_receive_record")
public class DriverEcardReceiveRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long driverEcardInventoryId;
    private Long driverId;
    private String driverName;
    private Long regionalId;
    private String regionalName;
    private Integer rewardType;
    private String receiveEmail;
    private Integer status;
    private LocalDateTime expiredTime;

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
