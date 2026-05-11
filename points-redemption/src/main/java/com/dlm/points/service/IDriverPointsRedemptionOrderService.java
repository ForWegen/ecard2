package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.entity.DriverPointsRedemptionOrder;

public interface IDriverPointsRedemptionOrderService extends IService<DriverPointsRedemptionOrder> {

    /**
     * 司机兑换积分（模拟示例）
     * @param driverId 司机ID
     * @param points 需要扣减的积分
     * @return 是否成功
     */
    boolean redeemPoints(Long driverId, Integer points);
}
