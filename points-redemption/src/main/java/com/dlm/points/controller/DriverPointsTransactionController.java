package com.dlm.points.controller;

import com.dlm.points.common.ApiResponse;
import com.dlm.points.entity.DriverPointsTransaction;
import com.dlm.points.service.IDriverPointsTransactionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 司机积分流水接口。
 */
@RestController
@RequestMapping("/driver-points-transaction")
public class DriverPointsTransactionController {

    private final IDriverPointsTransactionService service;

    public DriverPointsTransactionController(IDriverPointsTransactionService service) {
        this.service = service;
    }

    /**
     * 查询司机积分流水。
     *
     * @param driverId 司机 ID
     * @return 流水列表
     */
    @GetMapping("/driver/{driverId}")
    public ApiResponse<List<DriverPointsTransaction>> listByDriverId(@PathVariable("driverId") Long driverId) {
        return ApiResponse.success(service.listByDriverId(driverId));
    }
}
