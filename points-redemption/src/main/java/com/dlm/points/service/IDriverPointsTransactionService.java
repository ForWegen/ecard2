package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.entity.DriverPointsTransaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分流水服务。
 */
public interface IDriverPointsTransactionService extends IService<DriverPointsTransaction> {

    /**
     * 创建一笔积分流水。
     *
     * @param transactionNo 流水号
     * @param driverId 司机 ID
     * @param transactionType 流水类型
     * @param pointsSource 积分来源
     * @param sourceId 业务来源 ID
     * @param pointsChange 积分变动值
     * @param beforePoints 变动前积分
     * @param afterPoints 变动后积分
     * @param expireTime 过期时间
     * @return 积分流水
     */
    DriverPointsTransaction createTransaction(String transactionNo,
                                             Long driverId,
                                             Integer transactionType,
                                             Integer pointsSource,
                                             String sourceId,
                                             BigDecimal pointsChange,
                                             BigDecimal beforePoints,
                                             BigDecimal afterPoints,
                                             LocalDateTime expireTime);

    /**
     * 查询司机积分流水。
     *
     * @param driverId 司机 ID
     * @return 流水列表
     */
    List<DriverPointsTransaction> listByDriverId(Long driverId);
}
