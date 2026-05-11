package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverEcardInventoryLog;
import com.dlm.points.mapper.DriverEcardInventoryLogMapper;
import com.dlm.points.service.IDriverEcardInventoryLogService;
import org.springframework.stereotype.Service;

/**
 * 电子卡库存日志服务实现。
 */
@Service
public class DriverEcardInventoryLogServiceImpl extends ServiceImpl<DriverEcardInventoryLogMapper, DriverEcardInventoryLog> implements IDriverEcardInventoryLogService {

    /**
     * {@inheritDoc}
     */
    @Override
    public DriverEcardInventoryLog createLog(Long inventoryId, Integer type, String content) {
        DriverEcardInventoryLog log = new DriverEcardInventoryLog();
        log.setDriverEcardInventoryId(inventoryId);
        log.setType(type);
        log.setContent(content);
        save(log);
        return log;
    }
}
