package com.dlm.points.controller;

import com.dlm.points.common.ApiResponse;
import com.dlm.points.entity.DriverEcardReceiveRecord;
import com.dlm.points.service.IDriverEcardReceiveRecordService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 电子卡领取记录接口。
 */
@RestController
@RequestMapping("/driver-ecard-receive-record")
public class DriverEcardReceiveRecordController {

    private final IDriverEcardReceiveRecordService service;

    public DriverEcardReceiveRecordController(IDriverEcardReceiveRecordService service) {
        this.service = service;
    }

    /**
     * 查询司机电子卡领取记录。
     *
     * @param driverId 司机 ID
     * @return 领取记录列表
     */
    @GetMapping("/driver/{driverId}")
    public ApiResponse<List<DriverEcardReceiveRecord>> listByDriverId(@PathVariable("driverId") Long driverId) {
        return ApiResponse.success(service.listByDriverId(driverId));
    }
}
