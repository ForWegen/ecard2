package com.dlm.points.controller;

import com.dlm.points.common.ApiResponse;
import com.dlm.points.dto.request.PointsRedeemRequest;
import com.dlm.points.entity.DriverPointsRedemptionOrder;
import com.dlm.points.service.IDriverPointsRedemptionOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 司机积分兑换接口。
 */
@RestController
@RequestMapping("/driver-points-redemption-order")
public class DriverPointsRedemptionOrderController {

    private final IDriverPointsRedemptionOrderService service;

    public DriverPointsRedemptionOrderController(IDriverPointsRedemptionOrderService service) {
        this.service = service;
    }

    /**
     * 创建司机积分兑换订单。
     *
     * @param request 兑换请求
     * @return 兑换订单
     */
    @PostMapping("/redeem")
    public ApiResponse<DriverPointsRedemptionOrder> redeem(@RequestBody PointsRedeemRequest request) {
        return ApiResponse.success(service.createRedemptionOrder(request));
    }

    /**
     * 查询司机兑换订单。
     *
     * @param driverId 司机 ID
     * @return 订单列表
     */
    @GetMapping("/driver/{driverId}")
    public ApiResponse<List<DriverPointsRedemptionOrder>> listByDriverId(@PathVariable("driverId") Long driverId) {
        return ApiResponse.success(service.listByDriverId(driverId));
    }
}
