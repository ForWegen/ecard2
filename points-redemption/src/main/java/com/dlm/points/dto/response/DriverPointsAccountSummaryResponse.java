package com.dlm.points.dto.response;

import java.math.BigDecimal;

/**
 * 司机积分账户摘要。
 */
public class DriverPointsAccountSummaryResponse {

    /** 账户 ID。 */
    private Long accountId;

    /** 司机 ID。 */
    private Long driverId;

    /** 账户总积分。 */
    private Integer totalPoints;

    /** 冻结积分。 */
    private Integer freezePoints;

    /** 当前可用积分。 */
    private Integer availablePoints;

    /** 余额台账剩余积分。 */
    private BigDecimal balanceRemainPoints;

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Integer getFreezePoints() {
        return freezePoints;
    }

    public void setFreezePoints(Integer freezePoints) {
        this.freezePoints = freezePoints;
    }

    public Integer getAvailablePoints() {
        return availablePoints;
    }

    public void setAvailablePoints(Integer availablePoints) {
        this.availablePoints = availablePoints;
    }

    public BigDecimal getBalanceRemainPoints() {
        return balanceRemainPoints;
    }

    public void setBalanceRemainPoints(BigDecimal balanceRemainPoints) {
        this.balanceRemainPoints = balanceRemainPoints;
    }
}
