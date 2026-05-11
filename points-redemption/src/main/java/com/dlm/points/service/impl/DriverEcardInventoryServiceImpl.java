package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.common.BusinessException;
import com.dlm.points.common.ErrorCode;
import com.dlm.points.constant.PointsBusinessConstants;
import com.dlm.points.entity.DriverEcardInventory;
import com.dlm.points.mapper.DriverEcardInventoryMapper;
import com.dlm.points.service.IDriverEcardInventoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 电子卡库存服务实现。
 */
@Service
public class DriverEcardInventoryServiceImpl extends ServiceImpl<DriverEcardInventoryMapper, DriverEcardInventory> implements IDriverEcardInventoryService {

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverEcardInventory allocateAvailableCard(Integer ecardType, BigDecimal amount) {
        try {
            return allocateAvailableCards(ecardType, amount, 1).get(0);
        } catch (BusinessException ex) {
            if (ErrorCode.ECARD_NOT_AVAILABLE.equals(ex.getErrorCode())) {
                return null;
            }
            throw ex;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<DriverEcardInventory> allocateAvailableCards(Integer ecardType, BigDecimal amount, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("电子卡分配数量必须大于 0");
        }
        List<DriverEcardInventory> lockedCards = baseMapper.selectAvailableCardsForUpdate(ecardType, amount, quantity);
        if (lockedCards == null || lockedCards.size() < quantity) {
            throw new BusinessException(ErrorCode.ECARD_NOT_AVAILABLE, "可分配电子卡数量不足");
        }
        LocalDateTime distributeTime = LocalDateTime.now();
        List<DriverEcardInventory> allocatedCards = new ArrayList<DriverEcardInventory>(quantity);
        for (DriverEcardInventory lockedCard : lockedCards) {
            DriverEcardInventory updated = new DriverEcardInventory();
            updated.setStatus(PointsBusinessConstants.ECARD_STATUS_ALLOCATED);
            updated.setDistributeTime(distributeTime);
            boolean success = update(updated, new UpdateWrapper<DriverEcardInventory>()
                    .eq("id", lockedCard.getId())
                    .eq("del_flag", 0));
            if (!success) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "电子卡库存状态更新失败");
            }
            lockedCard.setStatus(PointsBusinessConstants.ECARD_STATUS_ALLOCATED);
            lockedCard.setDistributeTime(distributeTime);
            allocatedCards.add(lockedCard);
        }
        return allocatedCards;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<DriverEcardInventory> listAvailableCards(Integer ecardType, BigDecimal amount) {
        QueryWrapper<DriverEcardInventory> queryWrapper = new QueryWrapper<DriverEcardInventory>()
                .eq("status", PointsBusinessConstants.ECARD_STATUS_AVAILABLE)
                .eq("del_flag", 0)
                .orderByAsc("id");
        if (ecardType != null) {
            queryWrapper.eq("type", ecardType);
        }
        if (amount != null) {
            queryWrapper.eq("amount", amount);
        }
        List<DriverEcardInventory> cards = list(queryWrapper);
        return cards == null ? new ArrayList<DriverEcardInventory>() : cards;
    }
}
