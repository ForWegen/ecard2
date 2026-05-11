package com.dlm.points.dto.request;

/**
 * 积分发放请求。
 */
public class PointsGrantRequest {

    /** 司机 ID。 */
    private Long driverId;

    /** 发放积分。 */
    private Integer points;

    /** 外部流水号，可选。 */
    private String transactionNo;

    /** 业务来源 ID，可选。 */
    private String sourceId;

    /** 积分来源类型，可选。 */
    private Integer pointsSource;

    /** 过期时间戳，毫秒，可选。 */
    private Long expireTimestamp;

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

    public String getTransactionNo() {
        return transactionNo;
    }

    public void setTransactionNo(String transactionNo) {
        this.transactionNo = transactionNo;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public Integer getPointsSource() {
        return pointsSource;
    }

    public void setPointsSource(Integer pointsSource) {
        this.pointsSource = pointsSource;
    }

    public Long getExpireTimestamp() {
        return expireTimestamp;
    }

    public void setExpireTimestamp(Long expireTimestamp) {
        this.expireTimestamp = expireTimestamp;
    }
}
