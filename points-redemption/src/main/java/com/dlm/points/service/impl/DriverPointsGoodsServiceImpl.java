package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverPointsGoods;
import com.dlm.points.mapper.DriverPointsGoodsMapper;
import com.dlm.points.service.IDriverPointsGoodsService;
import org.springframework.stereotype.Service;

@Service
public class DriverPointsGoodsServiceImpl extends ServiceImpl<DriverPointsGoodsMapper, DriverPointsGoods> implements IDriverPointsGoodsService {
}
