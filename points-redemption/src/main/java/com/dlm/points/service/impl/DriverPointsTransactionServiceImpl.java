package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverPointsTransaction;
import com.dlm.points.mapper.DriverPointsTransactionMapper;
import com.dlm.points.service.IDriverPointsTransactionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分流水服务实现。
 */
@Service
public class DriverPointsTransactionServiceImpl extends ServiceImpl<DriverPointsTransactionMapper, DriverPointsTransaction> implements IDriverPointsTransactionService {

    /**
     * {@inheritDoc}
     */
    @Override
    public DriverPointsTransaction createTransaction(String transactionNo,
                                                     Long driverId,
                                                     Integer transactionType,
                                                     Integer pointsSource,
                                                     String sourceId,
                                                     BigDecimal pointsChange,
                                                     BigDecimal beforePoints,
                                                     BigDecimal afterPoints,
                                                     LocalDateTime expireTime) {
        DriverPointsTransaction transaction = new DriverPointsTransaction();
        transaction.setTransactionNo(transactionNo);
        transaction.setDriverId(driverId);
        transaction.setTransactionType(transactionType);
        transaction.setPointsSource(pointsSource);
        transaction.setSourceId(sourceId);
        transaction.setPointsChange(pointsChange);
        transaction.setBeforePoints(beforePoints);
        transaction.setAfterPoints(afterPoints);
        transaction.setExpireTime(expireTime);
        transaction.setExpireTimestamp(expireTime == null ? null : expireTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        transaction.setDelFlag(0);
        save(transaction);
        return transaction;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<DriverPointsTransaction> listByDriverId(Long driverId) {
        if (driverId == null) {
            return new ArrayList<DriverPointsTransaction>();
        }
        return list(new QueryWrapper<DriverPointsTransaction>()
                .eq("driver_id", driverId)
                .eq("del_flag", 0)
                .orderByDesc("id"));
    }
}
