package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.common.BusinessException;
import com.dlm.points.common.ErrorCode;
import com.dlm.points.constant.PointsBusinessConstants;
import com.dlm.points.dto.request.PointsFreezeRequest;
import com.dlm.points.entity.DriverPointsAccount;
import com.dlm.points.entity.DriverPointsFreeze;
import com.dlm.points.mapper.DriverPointsAccountMapper;
import com.dlm.points.mapper.DriverPointsFreezeMapper;
import com.dlm.points.service.IDriverPointsFreezeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 司机积分冻结服务实现。
 */
@Service
public class DriverPointsFreezeServiceImpl extends ServiceImpl<DriverPointsFreezeMapper, DriverPointsFreeze> implements IDriverPointsFreezeService {

    private final DriverPointsAccountMapper driverPointsAccountMapper;

    public DriverPointsFreezeServiceImpl(DriverPointsAccountMapper driverPointsAccountMapper) {
        this.driverPointsAccountMapper = driverPointsAccountMapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean freeze(PointsFreezeRequest request) {
        validateRequest(request);
        long changeTimestamp = System.currentTimeMillis();
        int affectedRows = driverPointsAccountMapper.freezeAvailablePoints(request.getDriverId(), request.getPoints(), changeTimestamp);
        if (affectedRows <= 0) {
            return false;
        }
        DriverPointsAccount account = getRequiredAccount(request.getDriverId());
        int availableAfter = defaultInt(account.getTotalPoints()) - defaultInt(account.getFreezePoints());
        saveFreezeRecord(request, availableAfter + request.getPoints(), request.getPoints(), availableAfter,
                PointsBusinessConstants.FREEZE_TYPE_REDEEM);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean release(PointsFreezeRequest request) {
        validateRequest(request);
        long changeTimestamp = System.currentTimeMillis();
        int affectedRows = driverPointsAccountMapper.releaseFreezePoints(request.getDriverId(), request.getPoints(), changeTimestamp);
        if (affectedRows <= 0) {
            return false;
        }
        DriverPointsAccount account = getRequiredAccount(request.getDriverId());
        int availableAfter = defaultInt(account.getTotalPoints()) - defaultInt(account.getFreezePoints());
        saveFreezeRecord(request, availableAfter - request.getPoints(), request.getPoints(), availableAfter,
                PointsBusinessConstants.FREEZE_TYPE_RELEASE);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirm(PointsFreezeRequest request) {
        validateRequest(request);
        long changeTimestamp = System.currentTimeMillis();
        int affectedRows = driverPointsAccountMapper.confirmFrozenPoints(request.getDriverId(), request.getPoints(), changeTimestamp);
        if (affectedRows <= 0) {
            return false;
        }
        DriverPointsAccount account = getRequiredAccount(request.getDriverId());
        int availableAfter = defaultInt(account.getTotalPoints()) - defaultInt(account.getFreezePoints());
        saveFreezeRecord(request, availableAfter, request.getPoints(), availableAfter,
                PointsBusinessConstants.FREEZE_TYPE_CONFIRM);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<DriverPointsFreeze> listByDriverId(Long driverId) {
        if (driverId == null) {
            return new ArrayList<DriverPointsFreeze>();
        }
        return list(new QueryWrapper<DriverPointsFreeze>()
                .eq("driver_id", driverId)
                .eq("del_flag", 0)
                .orderByDesc("id"));
    }

    private void validateRequest(PointsFreezeRequest request) {
        if (request == null || request.getDriverId() == null || request.getPoints() == null || request.getPoints() <= 0) {
            throw new IllegalArgumentException("积分冻结参数不合法");
        }
        if (request.getOrderNo() == null || request.getOrderNo().trim().isEmpty()) {
            throw new IllegalArgumentException("业务单号不能为空");
        }
    }

    private DriverPointsAccount getRequiredAccount(Long driverId) {
        DriverPointsAccount account = driverPointsAccountMapper.selectByDriverId(driverId);
        if (account == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        return account;
    }

    private void saveFreezeRecord(PointsFreezeRequest request, int startPoints, int points, int endPoints, int freezeType) {
        DriverPointsFreeze freeze = new DriverPointsFreeze();
        freeze.setOrderNo(request.getOrderNo());
        freeze.setDriverId(request.getDriverId());
        freeze.setFreezeType(freezeType);
        freeze.setStartPoints(BigDecimal.valueOf(startPoints));
        freeze.setPoints(BigDecimal.valueOf(points));
        freeze.setEndPoints(BigDecimal.valueOf(endPoints));
        freeze.setDelFlag(0);
        save(freeze);
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }
}
