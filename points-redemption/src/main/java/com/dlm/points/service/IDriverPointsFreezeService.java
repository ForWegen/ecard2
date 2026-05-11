package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.dto.request.PointsFreezeRequest;
import com.dlm.points.entity.DriverPointsFreeze;

import java.util.List;

/**
 * 司机积分冻结服务。
 */
public interface IDriverPointsFreezeService extends IService<DriverPointsFreeze> {

    /**
     * 冻结积分。
     *
     * @param request 冻结请求
     * @return 是否成功
     */
    boolean freeze(PointsFreezeRequest request);

    /**
     * 释放冻结积分。
     *
     * @param request 冻结请求
     * @return 是否成功
     */
    boolean release(PointsFreezeRequest request);

    /**
     * 确认扣减冻结积分。
     *
     * @param request 冻结请求
     * @return 是否成功
     */
    boolean confirm(PointsFreezeRequest request);

    /**
     * 查询司机冻结记录。
     *
     * @param driverId 司机 ID
     * @return 冻结记录列表
     */
    List<DriverPointsFreeze> listByDriverId(Long driverId);
}
