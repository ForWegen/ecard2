package com.dlm.points.task;

import com.dlm.points.service.IDriverPointsBalanceService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 司机积分余额过期任务。
 */
@Component
public class DriverPointsBalanceExpireTask {

    private final IDriverPointsBalanceService driverPointsBalanceService;

    public DriverPointsBalanceExpireTask(IDriverPointsBalanceService driverPointsBalanceService) {
        this.driverPointsBalanceService = driverPointsBalanceService;
    }

    /**
     * 定时执行积分余额过期处理。
     */
    @Scheduled(cron = "${points.balance.expire-cron:0 0/30 * * * ?}")
    public void expireBalances() {
        driverPointsBalanceService.expireBalances();
    }
}
