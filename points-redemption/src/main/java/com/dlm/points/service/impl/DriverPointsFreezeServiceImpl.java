package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverPointsFreeze;
import com.dlm.points.mapper.DriverPointsFreezeMapper;
import com.dlm.points.service.IDriverPointsFreezeService;
import org.springframework.stereotype.Service;

@Service
public class DriverPointsFreezeServiceImpl extends ServiceImpl<DriverPointsFreezeMapper, DriverPointsFreeze> implements IDriverPointsFreezeService {
}
