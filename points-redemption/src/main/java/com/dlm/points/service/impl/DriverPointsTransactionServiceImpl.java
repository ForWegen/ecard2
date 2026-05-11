package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverPointsTransaction;
import com.dlm.points.mapper.DriverPointsTransactionMapper;
import com.dlm.points.service.IDriverPointsTransactionService;
import org.springframework.stereotype.Service;

@Service
public class DriverPointsTransactionServiceImpl extends ServiceImpl<DriverPointsTransactionMapper, DriverPointsTransaction> implements IDriverPointsTransactionService {
}
