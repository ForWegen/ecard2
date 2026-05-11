package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverPointsBalance;
import com.dlm.points.mapper.DriverPointsBalanceMapper;
import com.dlm.points.service.IDriverPointsBalanceService;
import org.springframework.stereotype.Service;

@Service
public class DriverPointsBalanceServiceImpl extends ServiceImpl<DriverPointsBalanceMapper, DriverPointsBalance> implements IDriverPointsBalanceService {
}
