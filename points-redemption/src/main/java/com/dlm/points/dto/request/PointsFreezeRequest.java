package com.dlm.points.dto.request;

/**
 * 积分冻结请求。
 */
public class PointsFreezeRequest {

    /** 订单号或业务号。 */
    private String orderNo;

    /** 司机 ID。 */
    private Long driverId;

    /** 冻结积分。 */
    private Integer points;

    /** 冻结类型。 */
    private Integer freezeType;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Integer getFreezeType() {
        return freezeType;
    }

    public void setFreezeType(Integer freezeType) {
        this.freezeType = freezeType;
    }
}
