package com.dlm.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dlm_attachment_file")
public class AttachmentFile {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bizId;
    private String bizTable;
    private Integer bizType;
    private String filePath;
    private String fileType;
    private String fileName;
    private String fileSize;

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
