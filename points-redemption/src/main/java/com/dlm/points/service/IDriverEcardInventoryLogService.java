package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.entity.DriverEcardInventoryLog;

/**
 * 电子卡库存日志服务。
 */
public interface IDriverEcardInventoryLogService extends IService<DriverEcardInventoryLog> {

    /**
     * 创建电子卡库存日志。
     *
     * @param inventoryId 库存 ID
     * @param type 日志类型
     * @param content 日志内容
     * @return 库存日志
     */
    DriverEcardInventoryLog createLog(Long inventoryId, Integer type, String content);
}
