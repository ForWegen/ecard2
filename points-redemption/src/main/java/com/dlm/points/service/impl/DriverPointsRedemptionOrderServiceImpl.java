package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverPointsRedemptionOrder;
import com.dlm.points.mapper.DriverPointsRedemptionOrderMapper;
import com.dlm.points.service.IDriverPointsRedemptionOrderService;
import org.springframework.stereotype.Service;

@Service
public class DriverPointsRedemptionOrderServiceImpl extends ServiceImpl<DriverPointsRedemptionOrderMapper, DriverPointsRedemptionOrder> implements IDriverPointsRedemptionOrderService {
}
