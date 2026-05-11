package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.common.BusinessException;
import com.dlm.points.common.ErrorCode;
import com.dlm.points.constant.PointsBusinessConstants;
import com.dlm.points.dto.request.PointsGrantRequest;
import com.dlm.points.entity.DriverPointsAccount;
import com.dlm.points.entity.DriverPointsBalance;
import com.dlm.points.mapper.DriverPointsAccountMapper;
import com.dlm.points.mapper.DriverPointsBalanceMapper;
import com.dlm.points.service.IDriverPointsBalanceService;
import com.dlm.points.service.IDriverPointsTransactionService;
import com.dlm.points.util.PointsNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 司机积分余额服务实现。
 */
@Service
public class DriverPointsBalanceServiceImpl extends ServiceImpl<DriverPointsBalanceMapper, DriverPointsBalance> implements IDriverPointsBalanceService {

    private final DriverPointsAccountMapper driverPointsAccountMapper;
    private final IDriverPointsTransactionService driverPointsTransactionService;

    public DriverPointsBalanceServiceImpl(DriverPointsAccountMapper driverPointsAccountMapper,
                                          IDriverPointsTransactionService driverPointsTransactionService) {
        this.driverPointsAccountMapper = driverPointsAccountMapper;
        this.driverPointsTransactionService = driverPointsTransactionService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<DriverPointsBalance> listByDriverId(Long driverId) {
        if (driverId == null) {
            return new ArrayList<DriverPointsBalance>();
        }
        QueryWrapper<DriverPointsBalance> queryWrapper = new QueryWrapper<DriverPointsBalance>()
                .eq("driver_id", driverId)
                .eq("del_flag", 0);
        List<DriverPointsBalance> balances = list(queryWrapper);
        balances.sort(Comparator
                .comparing(DriverPointsBalance::getExpireTimestamp, Comparator.nullsLast(Long::compareTo))
                .thenComparing(DriverPointsBalance::getId, Comparator.nullsLast(Long::compareTo)));
        markExpiredBalances(balances);
        return balances;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal sumAvailablePoints(Long driverId) {
        BigDecimal total = BigDecimal.ZERO;
        for (DriverPointsBalance balance : listByDriverId(driverId)) {
            if (isBalanceAvailable(balance)) {
                total = total.add(defaultDecimal(balance.getRemainPoints()));
            }
        }
        return total;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverPointsBalance createBalance(PointsGrantRequest request, String transactionNo) {
        if (request == null || request.getDriverId() == null || request.getPoints() == null || request.getPoints() <= 0) {
            throw new IllegalArgumentException("积分余额创建参数不合法");
        }
        DriverPointsBalance balance = new DriverPointsBalance();
        BigDecimal totalPoints = BigDecimal.valueOf(request.getPoints().longValue());
        balance.setDriverId(request.getDriverId());
        balance.setTransactionNo(transactionNo);
        balance.setSourceId(request.getSourceId());
        balance.setTotalPoints(totalPoints);
        balance.setUsedPoints(BigDecimal.ZERO);
        balance.setRemainPoints(totalPoints);
        balance.setExpireTimestamp(request.getExpireTimestamp());
        balance.setExpireTime(toLocalDateTime(request.getExpireTimestamp()));
        balance.setStatus(PointsBusinessConstants.BALANCE_STATUS_ACTIVE);
        balance.setDelFlag(0);
        save(balance);
        return balance;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consumePoints(Long driverId, BigDecimal points, String sourceId, String transactionNo) {
        if (driverId == null || points == null || points.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("积分扣减参数不合法");
        }
        BigDecimal remainToConsume = points;
        List<DriverPointsBalance> balances = baseMapper.selectConsumableBalancesForUpdate(driverId);
        for (DriverPointsBalance balance : balances) {
            BigDecimal available = defaultDecimal(balance.getRemainPoints());
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal used = available.min(remainToConsume);
            balance.setTransactionNo(transactionNo);
            balance.setSourceId(sourceId);
            balance.setUsedPoints(defaultDecimal(balance.getUsedPoints()).add(used));
            balance.setRemainPoints(available.subtract(used));
            balance.setStatus(balance.getRemainPoints().compareTo(BigDecimal.ZERO) == 0
                    ? PointsBusinessConstants.BALANCE_STATUS_USED
                    : PointsBusinessConstants.BALANCE_STATUS_ACTIVE);
            updateById(balance);
            remainToConsume = remainToConsume.subtract(used);
            if (remainToConsume.compareTo(BigDecimal.ZERO) == 0) {
                return;
            }
        }
        throw new BusinessException(ErrorCode.BALANCE_NOT_ENOUGH);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int expireBalances() {
        List<DriverPointsBalance> expiredBalances = baseMapper.selectExpiredBalancesForUpdate();
        int processedCount = 0;
        for (DriverPointsBalance balance : expiredBalances) {
            processedCount += expireSingleBalance(balance);
        }
        return processedCount;
    }

    private void markExpiredBalances(List<DriverPointsBalance> balances) {
        LocalDateTime now = LocalDateTime.now();
        for (DriverPointsBalance balance : balances) {
            if (balance.getExpireTime() != null
                    && balance.getExpireTime().isBefore(now)
                    && defaultDecimal(balance.getRemainPoints()).compareTo(BigDecimal.ZERO) > 0) {
                balance.setStatus(PointsBusinessConstants.BALANCE_STATUS_EXPIRED);
            }
        }
    }

    private boolean isBalanceAvailable(DriverPointsBalance balance) {
        return balance != null
                && (balance.getStatus() == null || balance.getStatus().equals(PointsBusinessConstants.BALANCE_STATUS_ACTIVE))
                && (balance.getExpireTime() == null || balance.getExpireTime().isAfter(LocalDateTime.now()))
                && defaultDecimal(balance.getRemainPoints()).compareTo(BigDecimal.ZERO) > 0;
    }

    private LocalDateTime toLocalDateTime(Long timestamp) {
        if (timestamp == null) {
            return null;
        }
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
    }

    private BigDecimal defaultDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private int expireSingleBalance(DriverPointsBalance balance) {
        BigDecimal expiredPoints = defaultDecimal(balance.getRemainPoints());
        if (expiredPoints.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        int expiredIntPoints = expiredPoints.intValue();
        DriverPointsAccount account = driverPointsAccountMapper.selectByDriverId(balance.getDriverId());
        if (account == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        long changeTimestamp = System.currentTimeMillis();
        int affectedRows = driverPointsAccountMapper.deductAvailablePoints(balance.getDriverId(), expiredIntPoints, changeTimestamp);
        if (affectedRows <= 0) {
            throw new BusinessException(ErrorCode.EXPIRE_FAILED, "存在已过期但不可扣减的积分余额");
        }
        balance.setUsedPoints(defaultDecimal(balance.getUsedPoints()).add(expiredPoints));
        balance.setRemainPoints(BigDecimal.ZERO);
        balance.setStatus(PointsBusinessConstants.BALANCE_STATUS_EXPIRED);
        balance.setSourceId("BALANCE_EXPIRE:" + balance.getId());
        updateById(balance);
        DriverPointsAccount afterAccount = driverPointsAccountMapper.selectByDriverId(balance.getDriverId());
        String transactionNo = PointsNoGenerator.generateTransactionNo();
        driverPointsTransactionService.createTransaction(
                transactionNo,
                balance.getDriverId(),
                PointsBusinessConstants.TRANSACTION_TYPE_EXPIRE,
                PointsBusinessConstants.POINTS_SOURCE_EXPIRE,
                String.valueOf(balance.getId()),
                expiredPoints.negate(),
                BigDecimal.valueOf(defaultInt(account.getTotalPoints())),
                BigDecimal.valueOf(defaultInt(afterAccount.getTotalPoints())),
                balance.getExpireTime()
        );
        return 1;
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }
}
