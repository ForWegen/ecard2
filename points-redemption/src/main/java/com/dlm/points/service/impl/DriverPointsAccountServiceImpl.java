package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverPointsAccount;
import com.dlm.points.mapper.DriverPointsAccountMapper;
import com.dlm.points.service.IDriverPointsAccountService;
import org.springframework.stereotype.Service;

@Service
public class DriverPointsAccountServiceImpl extends ServiceImpl<DriverPointsAccountMapper, DriverPointsAccount> implements IDriverPointsAccountService {
}
