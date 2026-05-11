package com.dlm.points.controller;

import com.dlm.points.common.ApiResponse;
import com.dlm.points.common.BusinessException;
import com.dlm.points.common.ErrorCode;
import com.dlm.points.dto.request.PointsGrantRequest;
import com.dlm.points.dto.response.DriverPointsAccountSummaryResponse;
import com.dlm.points.entity.DriverPointsAccount;
import com.dlm.points.service.IDriverPointsAccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 司机积分账户接口。
 */
@RestController
@RequestMapping("/driver-points-account")
public class DriverPointsAccountController {

    private final IDriverPointsAccountService service;

    public DriverPointsAccountController(IDriverPointsAccountService service) {
        this.service = service;
    }

    /**
     * 按账户主键查询积分账户。
     *
     * @param id 账户 ID
     * @return 积分账户
     */
    @GetMapping("/{id}")
    public ApiResponse<DriverPointsAccount> getById(@PathVariable("id") Long id) {
        DriverPointsAccount account = service.getById(id);
        if (account == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return ApiResponse.success(account);
    }

    /**
     * 按司机 ID 查询账户摘要。
     *
     * @param driverId 司机 ID
     * @return 账户摘要
     */
    @GetMapping("/driver/{driverId}")
    public ApiResponse<DriverPointsAccountSummaryResponse> getByDriverId(@PathVariable("driverId") Long driverId) {
        DriverPointsAccountSummaryResponse summary = service.getAccountSummary(driverId);
        if (summary == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        return ApiResponse.success(summary);
    }

    /**
     * 发放司机积分。
     *
     * @param request 发放请求
     * @return 发放后的积分账户
     */
    @PostMapping("/grant")
    public ApiResponse<DriverPointsAccount> grantPoints(@RequestBody PointsGrantRequest request) {
        return ApiResponse.success(service.grantPoints(request));
    }
}
