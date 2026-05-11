package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.constant.PointsBusinessConstants;
import com.dlm.points.dto.request.PointsRedeemRequest;
import com.dlm.points.entity.DriverEcardInventory;
import com.dlm.points.entity.DriverEcardReceiveRecord;
import com.dlm.points.mapper.DriverEcardReceiveRecordMapper;
import com.dlm.points.service.IDriverEcardReceiveRecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 电子卡领取记录服务实现。
 */
@Service
public class DriverEcardReceiveRecordServiceImpl extends ServiceImpl<DriverEcardReceiveRecordMapper, DriverEcardReceiveRecord> implements IDriverEcardReceiveRecordService {

    /**
     * {@inheritDoc}
     */
    @Override
    public DriverEcardReceiveRecord createReceiveRecord(PointsRedeemRequest request, DriverEcardInventory inventory) {
        DriverEcardReceiveRecord record = new DriverEcardReceiveRecord();
        record.setDriverEcardInventoryId(inventory.getId());
        record.setDriverId(request.getDriverId());
        record.setDriverName(request.getDriverName());
        record.setRegionalId(request.getRegionalId());
        record.setRegionalName(request.getRegionalName());
        record.setRewardType(inventory.getType());
        record.setReceiveEmail(request.getReceiveEmail());
        record.setStatus(PointsBusinessConstants.RECEIVE_STATUS_PENDING);
        record.setExpiredTime(LocalDateTime.now().plusDays(30));
        record.setDelFlag(0);
        save(record);
        return record;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<DriverEcardReceiveRecord> listByDriverId(Long driverId) {
        if (driverId == null) {
            return new ArrayList<DriverEcardReceiveRecord>();
        }
        return list(new QueryWrapper<DriverEcardReceiveRecord>()
                .eq("driver_id", driverId)
                .eq("del_flag", 0)
                .orderByDesc("id"));
    }
}
