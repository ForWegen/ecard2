package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.dto.request.PointsGrantRequest;
import com.dlm.points.entity.DriverPointsBalance;

import java.math.BigDecimal;
import java.util.List;

/**
 * 司机积分余额服务。
 */
public interface IDriverPointsBalanceService extends IService<DriverPointsBalance> {

    /**
     * 查询司机有效积分余额。
     *
     * @param driverId 司机 ID
     * @return 积分余额列表
     */
    List<DriverPointsBalance> listByDriverId(Long driverId);

    /**
     * 汇总司机有效余额。
     *
     * @param driverId 司机 ID
     * @return 有效余额
     */
    BigDecimal sumAvailablePoints(Long driverId);

    /**
     * 创建一笔积分余额台账。
     *
     * @param request 发放请求
     * @param transactionNo 流水号
     * @return 创建后的余额台账
     */
    DriverPointsBalance createBalance(PointsGrantRequest request, String transactionNo);

    /**
     * 按先进先出扣减司机积分余额。
     *
     * @param driverId 司机 ID
     * @param points 扣减积分
     * @param sourceId 业务来源 ID
     * @param transactionNo 流水号
     */
    void consumePoints(Long driverId, BigDecimal points, String sourceId, String transactionNo);

    /**
     * 执行积分余额过期任务。
     *
     * @return 过期处理的余额笔数
     */
    int expireBalances();
}
