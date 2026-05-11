package com.dlm.points.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.dlm.points.common.ApiResponse;
import com.dlm.points.constant.PointsBusinessConstants;
import com.dlm.points.entity.DriverPointsGoods;
import com.dlm.points.service.IDriverPointsGoodsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 积分商品接口。
 */
@RestController
@RequestMapping("/driver-points-goods")
public class DriverPointsGoodsController {

    private final IDriverPointsGoodsService service;

    public DriverPointsGoodsController(IDriverPointsGoodsService service) {
        this.service = service;
    }

    /**
     * 查询已启用积分商品。
     *
     * @return 商品列表
     */
    @GetMapping("/available")
    public ApiResponse<List<DriverPointsGoods>> listAvailableGoods() {
        return ApiResponse.success(service.list(new QueryWrapper<DriverPointsGoods>()
                .eq("goods_status", PointsBusinessConstants.GOODS_STATUS_ENABLED)
                .eq("del_flag", 0)
                .orderByAsc("id")));
    }
}
