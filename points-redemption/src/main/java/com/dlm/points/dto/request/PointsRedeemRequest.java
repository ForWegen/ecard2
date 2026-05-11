package com.dlm.points.dto.request;

/**
 * 积分兑换请求。
 */
public class PointsRedeemRequest {

    /** 司机 ID。 */
    private Long driverId;

    /** 商品 ID。 */
    private Long goodsId;

    /** 司机姓名。 */
    private String driverName;

    /** 站点 ID。 */
    private Long siteId;

    /** 站点名称。 */
    private String siteName;

    /** 车队 ID。 */
    private Long fleetId;

    /** 车队名称。 */
    private String fleetName;

    /** 区域 ID。 */
    private Long regionalId;

    /** 区域名称。 */
    private String regionalName;

    /** 领取邮箱。 */
    private String receiveEmail;

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public Long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Long goodsId) {
        this.goodsId = goodsId;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public Long getSiteId() {
        return siteId;
    }

    public void setSiteId(Long siteId) {
        this.siteId = siteId;
    }

    public String getSiteName() {
        return siteName;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public Long getFleetId() {
        return fleetId;
    }

    public void setFleetId(Long fleetId) {
        this.fleetId = fleetId;
    }

    public String getFleetName() {
        return fleetName;
    }

    public void setFleetName(String fleetName) {
        this.fleetName = fleetName;
    }

    public Long getRegionalId() {
        return regionalId;
    }

    public void setRegionalId(Long regionalId) {
        this.regionalId = regionalId;
    }

    public String getRegionalName() {
        return regionalName;
    }

    public void setRegionalName(String regionalName) {
        this.regionalName = regionalName;
    }

    public String getReceiveEmail() {
        return receiveEmail;
    }

    public void setReceiveEmail(String receiveEmail) {
        this.receiveEmail = receiveEmail;
    }
}
