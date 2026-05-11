package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.common.BusinessException;
import com.dlm.points.common.ErrorCode;
import com.dlm.points.constant.PointsBusinessConstants;
import com.dlm.points.dto.request.PointsGrantRequest;
import com.dlm.points.dto.response.DriverPointsAccountSummaryResponse;
import com.dlm.points.entity.DriverPointsAccount;
import com.dlm.points.mapper.DriverPointsAccountMapper;
import com.dlm.points.service.IDriverPointsAccountService;
import com.dlm.points.service.IDriverPointsBalanceService;
import com.dlm.points.service.IDriverPointsTransactionService;
import com.dlm.points.util.PointsNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 司机积分账户服务实现。
 */
@Service
public class DriverPointsAccountServiceImpl extends ServiceImpl<DriverPointsAccountMapper, DriverPointsAccount> implements IDriverPointsAccountService {

    private final IDriverPointsBalanceService driverPointsBalanceService;
    private final IDriverPointsTransactionService driverPointsTransactionService;

    public DriverPointsAccountServiceImpl(IDriverPointsBalanceService driverPointsBalanceService,
                                          IDriverPointsTransactionService driverPointsTransactionService) {
        this.driverPointsBalanceService = driverPointsBalanceService;
        this.driverPointsTransactionService = driverPointsTransactionService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DriverPointsAccount getByDriverId(Long driverId) {
        if (driverId == null) {
            return null;
        }
        return baseMapper.selectByDriverId(driverId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DriverPointsAccountSummaryResponse getAccountSummary(Long driverId) {
        DriverPointsAccount account = getByDriverId(driverId);
        if (account == null) {
            return null;
        }
        DriverPointsAccountSummaryResponse response = new DriverPointsAccountSummaryResponse();
        response.setAccountId(account.getId());
        response.setDriverId(account.getDriverId());
        response.setTotalPoints(defaultInt(account.getTotalPoints()));
        response.setFreezePoints(defaultInt(account.getFreezePoints()));
        response.setAvailablePoints(defaultInt(account.getTotalPoints()) - defaultInt(account.getFreezePoints()));
        response.setBalanceRemainPoints(driverPointsBalanceService.sumAvailablePoints(driverId));
        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverPointsAccount grantPoints(PointsGrantRequest request) {
        validateGrantRequest(request);
        ensureAccountExists(request.getDriverId());
        DriverPointsAccount beforeAccount = getRequiredAccount(request.getDriverId());
        String transactionNo = isBlank(request.getTransactionNo()) ? PointsNoGenerator.generateTransactionNo() : request.getTransactionNo();
        long changeTimestamp = System.currentTimeMillis();
        int affectedRows = baseMapper.addPoints(request.getDriverId(), request.getPoints(), changeTimestamp);
        if (affectedRows <= 0) {
            throw new BusinessException(ErrorCode.GRANT_FAILED);
        }
        driverPointsBalanceService.createBalance(request, transactionNo);
        DriverPointsAccount afterAccount = getRequiredAccount(request.getDriverId());
        driverPointsTransactionService.createTransaction(
                transactionNo,
                request.getDriverId(),
                PointsBusinessConstants.TRANSACTION_TYPE_GRANT,
                request.getPointsSource() == null ? PointsBusinessConstants.POINTS_SOURCE_MANUAL : request.getPointsSource(),
                request.getSourceId(),
                BigDecimal.valueOf(request.getPoints().longValue()),
                BigDecimal.valueOf(defaultInt(beforeAccount.getTotalPoints())),
                BigDecimal.valueOf(defaultInt(afterAccount.getTotalPoints())),
                toLocalDateTime(request.getExpireTimestamp())
        );
        return afterAccount;
    }

    private void validateGrantRequest(PointsGrantRequest request) {
        if (request == null || request.getDriverId() == null || request.getPoints() == null || request.getPoints() <= 0) {
            throw new IllegalArgumentException("积分发放参数不合法");
        }
    }

    private void ensureAccountExists(Long driverId) {
        if (baseMapper.selectByDriverId(driverId) != null) {
            return;
        }
        DriverPointsAccount account = new DriverPointsAccount();
        account.setDriverId(driverId);
        account.setTotalPoints(0);
        account.setFreezePoints(0);
        account.setLastChangeTime(LocalDateTime.now());
        account.setLastChangeTimestamp(System.currentTimeMillis());
        account.setDelFlag(0);
        save(account);
    }

    private DriverPointsAccount getRequiredAccount(Long driverId) {
        DriverPointsAccount account = baseMapper.selectByDriverId(driverId);
        if (account == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        return account;
    }

    private LocalDateTime toLocalDateTime(Long timestamp) {
        if (timestamp == null) {
            return null;
        }
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
