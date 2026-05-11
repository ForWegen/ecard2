package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.dto.request.PointsGrantRequest;
import com.dlm.points.dto.response.DriverPointsAccountSummaryResponse;
import com.dlm.points.entity.DriverPointsAccount;

/**
 * 司机积分账户服务。
 */
public interface IDriverPointsAccountService extends IService<DriverPointsAccount> {

    /**
     * 按司机 ID 查询积分账户。
     *
     * @param driverId 司机 ID
     * @return 积分账户
     */
    DriverPointsAccount getByDriverId(Long driverId);

    /**
     * 查询司机积分账户摘要。
     *
     * @param driverId 司机 ID
     * @return 账户摘要
     */
    DriverPointsAccountSummaryResponse getAccountSummary(Long driverId);

    /**
     * 为司机发放积分。
     *
     * @param request 发放请求
     * @return 发放后的积分账户
     */
    DriverPointsAccount grantPoints(PointsGrantRequest request);
}
