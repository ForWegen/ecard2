package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverPointsRedemptionOrder;
import com.dlm.points.mapper.DriverPointsRedemptionOrderMapper;
import com.dlm.points.service.IDriverPointsRedemptionOrderService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class DriverPointsRedemptionOrderServiceImpl extends ServiceImpl<DriverPointsRedemptionOrderMapper, DriverPointsRedemptionOrder> implements IDriverPointsRedemptionOrderService {

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public boolean redeemPoints(Long driverId, Integer points) {
        RLock lock = redissonClient.getLock("redeem_points_lock:" + driverId);
        try {
            // 尝试加锁，最多等待3秒，上锁后10秒自动解锁
            if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                // 模拟业务逻辑：查询余额 -> 扣减积分 -> 生成订单
                System.out.println("成功获取锁，处理司机 " + driverId + " 的积分兑换，扣除 " + points);
                // 模拟处理耗时
                Thread.sleep(100);
                return true;
            } else {
                System.out.println("获取锁失败，司机 " + driverId + " 正在兑换中");
                return false;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("系统繁忙，请稍后重试", e);
        } finally {
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
