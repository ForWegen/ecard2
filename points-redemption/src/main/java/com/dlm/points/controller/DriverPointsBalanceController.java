package com.dlm.points.controller;

import com.dlm.points.common.ApiResponse;
import com.dlm.points.entity.DriverPointsBalance;
import com.dlm.points.service.IDriverPointsBalanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 司机积分余额接口。
 */
@RestController
@RequestMapping("/driver-points-balance")
public class DriverPointsBalanceController {

    private final IDriverPointsBalanceService service;

    public DriverPointsBalanceController(IDriverPointsBalanceService service) {
        this.service = service;
    }

    /**
     * 查询司机积分余额列表。
     *
     * @param driverId 司机 ID
     * @return 积分余额列表
     */
    @GetMapping("/driver/{driverId}")
    public ApiResponse<List<DriverPointsBalance>> listByDriverId(@PathVariable("driverId") Long driverId) {
        return ApiResponse.success(service.listByDriverId(driverId));
    }

    /**
     * 手动执行积分余额过期任务。
     *
     * @return 处理笔数
     */
    @PostMapping("/expire/run")
    public ApiResponse<Integer> expireBalances() {
        return ApiResponse.success(service.expireBalances());
    }
}
