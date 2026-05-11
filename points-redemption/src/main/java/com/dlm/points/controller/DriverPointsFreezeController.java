package com.dlm.points.controller;

import com.dlm.points.common.ApiResponse;
import com.dlm.points.dto.request.PointsFreezeRequest;
import com.dlm.points.entity.DriverPointsFreeze;
import com.dlm.points.service.IDriverPointsFreezeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 司机积分冻结接口。
 */
@RestController
@RequestMapping("/driver-points-freeze")
public class DriverPointsFreezeController {

    private final IDriverPointsFreezeService service;

    public DriverPointsFreezeController(IDriverPointsFreezeService service) {
        this.service = service;
    }

    /**
     * 冻结司机积分。
     *
     * @param request 冻结请求
     * @return 是否成功
     */
    @PostMapping("/freeze")
    public ApiResponse<Boolean> freeze(@RequestBody PointsFreezeRequest request) {
        return ApiResponse.success(service.freeze(request));
    }

    /**
     * 释放司机冻结积分。
     *
     * @param request 冻结请求
     * @return 是否成功
     */
    @PostMapping("/release")
    public ApiResponse<Boolean> release(@RequestBody PointsFreezeRequest request) {
        return ApiResponse.success(service.release(request));
    }

    /**
     * 确认扣减冻结积分。
     *
     * @param request 冻结请求
     * @return 是否成功
     */
    @PostMapping("/confirm")
    public ApiResponse<Boolean> confirm(@RequestBody PointsFreezeRequest request) {
        return ApiResponse.success(service.confirm(request));
    }

    /**
     * 查询司机冻结记录。
     *
     * @param driverId 司机 ID
     * @return 冻结记录列表
     */
    @GetMapping("/driver/{driverId}")
    public ApiResponse<List<DriverPointsFreeze>> listByDriverId(@PathVariable("driverId") Long driverId) {
        return ApiResponse.success(service.listByDriverId(driverId));
    }
}
