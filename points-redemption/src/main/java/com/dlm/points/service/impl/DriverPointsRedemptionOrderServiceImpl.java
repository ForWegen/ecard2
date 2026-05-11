package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.common.BusinessException;
import com.dlm.points.common.ErrorCode;
import com.dlm.points.constant.PointsBusinessConstants;
import com.dlm.points.dto.request.PointsFreezeRequest;
import com.dlm.points.dto.request.PointsRedeemRequest;
import com.dlm.points.entity.DriverEcardInventory;
import com.dlm.points.entity.DriverPointsAccount;
import com.dlm.points.entity.DriverPointsGoods;
import com.dlm.points.entity.DriverPointsRedemptionOrder;
import com.dlm.points.entity.DriverPointsRedemptionOrderItem;
import com.dlm.points.mapper.DriverPointsAccountMapper;
import com.dlm.points.mapper.DriverPointsRedemptionOrderMapper;
import com.dlm.points.service.IDriverEcardInventoryLogService;
import com.dlm.points.service.IDriverEcardInventoryService;
import com.dlm.points.service.IDriverEcardReceiveRecordService;
import com.dlm.points.service.IDriverPointsBalanceService;
import com.dlm.points.service.IDriverPointsFreezeService;
import com.dlm.points.service.IDriverPointsGoodsService;
import com.dlm.points.service.IDriverPointsRedemptionOrderItemService;
import com.dlm.points.service.IDriverPointsRedemptionOrderService;
import com.dlm.points.service.IDriverPointsTransactionService;
import com.dlm.points.util.PointsNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分兑换订单服务实现。
 */
@Service
public class DriverPointsRedemptionOrderServiceImpl extends ServiceImpl<DriverPointsRedemptionOrderMapper, DriverPointsRedemptionOrder> implements IDriverPointsRedemptionOrderService {

    private final DriverPointsAccountMapper driverPointsAccountMapper;
    private final IDriverPointsGoodsService driverPointsGoodsService;
    private final IDriverPointsFreezeService driverPointsFreezeService;
    private final IDriverPointsBalanceService driverPointsBalanceService;
    private final IDriverPointsTransactionService driverPointsTransactionService;
    private final IDriverEcardInventoryService driverEcardInventoryService;
    private final IDriverEcardReceiveRecordService driverEcardReceiveRecordService;
    private final IDriverEcardInventoryLogService driverEcardInventoryLogService;
    private final IDriverPointsRedemptionOrderItemService driverPointsRedemptionOrderItemService;

    public DriverPointsRedemptionOrderServiceImpl(DriverPointsAccountMapper driverPointsAccountMapper,
                                                  IDriverPointsGoodsService driverPointsGoodsService,
                                                  IDriverPointsFreezeService driverPointsFreezeService,
                                                  IDriverPointsBalanceService driverPointsBalanceService,
                                                  IDriverPointsTransactionService driverPointsTransactionService,
                                                  IDriverEcardInventoryService driverEcardInventoryService,
                                                  IDriverEcardReceiveRecordService driverEcardReceiveRecordService,
                                                  IDriverEcardInventoryLogService driverEcardInventoryLogService,
                                                  IDriverPointsRedemptionOrderItemService driverPointsRedemptionOrderItemService) {
        this.driverPointsAccountMapper = driverPointsAccountMapper;
        this.driverPointsGoodsService = driverPointsGoodsService;
        this.driverPointsFreezeService = driverPointsFreezeService;
        this.driverPointsBalanceService = driverPointsBalanceService;
        this.driverPointsTransactionService = driverPointsTransactionService;
        this.driverEcardInventoryService = driverEcardInventoryService;
        this.driverEcardReceiveRecordService = driverEcardReceiveRecordService;
        this.driverEcardInventoryLogService = driverEcardInventoryLogService;
        this.driverPointsRedemptionOrderItemService = driverPointsRedemptionOrderItemService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean redeemPoints(Long driverId, Integer points) {
        if (driverId == null || points == null || points <= 0) {
            throw new IllegalArgumentException("兑换参数不合法");
        }
        long changeTimestamp = System.currentTimeMillis();
        int affectedRows = driverPointsAccountMapper.deductAvailablePoints(driverId, points, changeTimestamp);
        return affectedRows > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverPointsRedemptionOrder createRedemptionOrder(PointsRedeemRequest request) {
        validateRedeemRequest(request);
        DriverPointsGoods goods = getRequiredGoods(request.getGoodsId());
        Integer pointsPrice = goods.getPointsPrice();
        if (pointsPrice == null || pointsPrice <= 0) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "兑换商品未配置积分价格");
        }
        DriverPointsAccount beforeAccount = getRequiredAccount(request.getDriverId());
        String orderNo = PointsNoGenerator.generateOrderNo();
        String transactionNo = PointsNoGenerator.generateTransactionNo();
        PointsFreezeRequest freezeRequest = new PointsFreezeRequest();
        freezeRequest.setOrderNo(orderNo);
        freezeRequest.setDriverId(request.getDriverId());
        freezeRequest.setPoints(pointsPrice);
        freezeRequest.setFreezeType(PointsBusinessConstants.FREEZE_TYPE_REDEEM);
        boolean frozen = driverPointsFreezeService.freeze(freezeRequest);
        if (!frozen) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_POINTS);
        }
        DriverEcardInventory inventory = driverEcardInventoryService.allocateAvailableCard(goods.getEcardType(), goods.getEcardFaceValue());
        if (inventory == null) {
            throw new BusinessException(ErrorCode.ECARD_NOT_AVAILABLE);
        }
        driverPointsBalanceService.consumePoints(
                request.getDriverId(),
                BigDecimal.valueOf(pointsPrice.longValue()),
                orderNo,
                transactionNo
        );
        boolean confirmed = driverPointsFreezeService.confirm(freezeRequest);
        if (!confirmed) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "积分确认扣减失败");
        }
        DriverPointsAccount afterAccount = getRequiredAccount(request.getDriverId());
        DriverPointsRedemptionOrder order = buildOrder(request, goods, inventory, orderNo, transactionNo);
        save(order);
        driverPointsRedemptionOrderItemService.save(buildOrderItem(orderNo, goods));
        driverEcardReceiveRecordService.createReceiveRecord(request, inventory);
        driverEcardInventoryLogService.createLog(inventory.getId(), PointsBusinessConstants.ECARD_LOG_TYPE_REDEEM,
                "订单" + orderNo + "兑换电子卡");
        driverPointsTransactionService.createTransaction(
                transactionNo,
                request.getDriverId(),
                PointsBusinessConstants.TRANSACTION_TYPE_REDEEM,
                PointsBusinessConstants.POINTS_SOURCE_REDEEM,
                orderNo,
                BigDecimal.valueOf(-pointsPrice.longValue()),
                BigDecimal.valueOf(defaultInt(beforeAccount.getTotalPoints())),
                BigDecimal.valueOf(defaultInt(afterAccount.getTotalPoints())),
                null
        );
        return order;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<DriverPointsRedemptionOrder> listByDriverId(Long driverId) {
        if (driverId == null) {
            return new ArrayList<DriverPointsRedemptionOrder>();
        }
        return list(new QueryWrapper<DriverPointsRedemptionOrder>()
                .eq("driver_id", driverId)
                .eq("del_flag", 0)
                .orderByDesc("id"));
    }

    private DriverPointsGoods getRequiredGoods(Long goodsId) {
        DriverPointsGoods goods = driverPointsGoodsService.getById(goodsId);
        if (goods == null || !Integer.valueOf(PointsBusinessConstants.GOODS_STATUS_ENABLED).equals(goods.getGoodsStatus())) {
            throw new BusinessException(ErrorCode.GOODS_NOT_AVAILABLE);
        }
        return goods;
    }

    private DriverPointsAccount getRequiredAccount(Long driverId) {
        DriverPointsAccount account = driverPointsAccountMapper.selectByDriverId(driverId);
        if (account == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        return account;
    }

    private DriverPointsRedemptionOrder buildOrder(PointsRedeemRequest request,
                                                   DriverPointsGoods goods,
                                                   DriverEcardInventory inventory,
                                                   String orderNo,
                                                   String transactionNo) {
        LocalDateTime now = LocalDateTime.now();
        long timestamp = System.currentTimeMillis();
        DriverPointsRedemptionOrder order = new DriverPointsRedemptionOrder();
        order.setOrderNo(orderNo);
        order.setTransactionNo(transactionNo);
        order.setEcardInventoryId(String.valueOf(inventory.getId()));
        order.setDriverId(request.getDriverId());
        order.setDriverName(request.getDriverName());
        order.setSiteId(request.getSiteId());
        order.setSiteName(request.getSiteName());
        order.setFleetId(request.getFleetId());
        order.setFleetName(request.getFleetName());
        order.setFlowStatus(PointsBusinessConstants.FLOW_STATUS_COMPLETED);
        order.setOrderStatus(PointsBusinessConstants.ORDER_STATUS_COMPLETED);
        order.setTotalPoints(BigDecimal.valueOf(goods.getPointsPrice().longValue()));
        order.setOrderCreateTime(now);
        order.setOrderCreateTimestamp(timestamp);
        order.setPointsDeductTime(now);
        order.setPointsDeductTimestamp(timestamp);
        order.setRedeemCompleteTime(now);
        order.setRedeemCompleteTimestamp(timestamp);
        order.setDelFlag(0);
        return order;
    }

    private DriverPointsRedemptionOrderItem buildOrderItem(String orderNo, DriverPointsGoods goods) {
        DriverPointsRedemptionOrderItem item = new DriverPointsRedemptionOrderItem();
        item.setOrderNo(orderNo);
        item.setGoodsNo(goods.getGoodsNo());
        item.setGoodsName(goods.getGoodsName());
        item.setGoodsNameEn(goods.getGoodsNameEn());
        item.setGoodsNameEs(goods.getGoodsNameEs());
        item.setGoodsType(goods.getGoodsType());
        item.setEcardType(goods.getEcardType());
        item.setEcardFaceValue(goods.getEcardFaceValue());
        item.setQuantity(1);
        item.setPointsPerUnit(BigDecimal.valueOf(goods.getPointsPrice().longValue()));
        item.setSubtotalPoints(BigDecimal.valueOf(goods.getPointsPrice().longValue()));
        item.setDelFlag(0);
        return item;
    }

    private void validateRedeemRequest(PointsRedeemRequest request) {
        if (request == null || request.getDriverId() == null || request.getGoodsId() == null) {
            throw new IllegalArgumentException("兑换参数不合法");
        }
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }
}
