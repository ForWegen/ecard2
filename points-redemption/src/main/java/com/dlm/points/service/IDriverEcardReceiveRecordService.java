package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.dto.request.PointsRedeemRequest;
import com.dlm.points.entity.DriverEcardInventory;
import com.dlm.points.entity.DriverEcardReceiveRecord;

import java.util.List;

/**
 * 电子卡领取记录服务。
 */
public interface IDriverEcardReceiveRecordService extends IService<DriverEcardReceiveRecord> {

    /**
     * 创建电子卡领取记录。
     *
     * @param request 兑换请求
     * @param inventory 电子卡库存
     * @return 领取记录
     */
    DriverEcardReceiveRecord createReceiveRecord(PointsRedeemRequest request, DriverEcardInventory inventory);

    /**
     * 查询司机领取记录。
     *
     * @param driverId 司机 ID
     * @return 领取记录列表
     */
    List<DriverEcardReceiveRecord> listByDriverId(Long driverId);
}
