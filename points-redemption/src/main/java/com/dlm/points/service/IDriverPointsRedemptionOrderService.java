package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.dto.request.PointsRedeemRequest;
import com.dlm.points.entity.DriverPointsRedemptionOrder;

import java.util.List;

/**
 * 积分兑换订单服务。
 */
public interface IDriverPointsRedemptionOrderService extends IService<DriverPointsRedemptionOrder> {

    /**
     * 兼容原有的简单积分扣减能力。
     *
     * @param driverId 司机 ID
     * @param points 需要扣减的积分
     * @return 是否成功
     */
    boolean redeemPoints(Long driverId, Integer points);

    /**
     * 创建一笔积分兑换订单。
     *
     * @param request 兑换请求
     * @return 兑换订单
     */
    DriverPointsRedemptionOrder createRedemptionOrder(PointsRedeemRequest request);

    /**
     * 按司机查询兑换订单。
     *
     * @param driverId 司机 ID
     * @return 兑换订单列表
     */
    List<DriverPointsRedemptionOrder> listByDriverId(Long driverId);
}
