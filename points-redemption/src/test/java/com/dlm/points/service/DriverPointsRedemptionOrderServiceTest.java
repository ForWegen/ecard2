package com.dlm.points.service;

import com.dlm.points.service.impl.DriverPointsRedemptionOrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DriverPointsRedemptionOrderServiceTest {

    @Mock
    private RedissonClient redissonClient;

    @Mock
    private RLock rLock;

    @InjectMocks
    private DriverPointsRedemptionOrderServiceImpl orderService;

    @BeforeEach
    public void setUp() {
        when(redissonClient.getLock(anyString())).thenReturn(rLock);
    }

    @Test
    public void testRedeemPoints_Success() throws InterruptedException {
        // 模拟成功获取锁
        when(rLock.tryLock(eq(3L), eq(10L), eq(TimeUnit.SECONDS))).thenReturn(true);
        // 模拟当前线程持有锁
        when(rLock.isHeldByCurrentThread()).thenReturn(true);

        boolean result = orderService.redeemPoints(1001L, 500);

        assertTrue(result, "应该返回true，表示兑换成功");
        verify(rLock, times(1)).unlock();
    }

    @Test
    public void testRedeemPoints_LockFailed() throws InterruptedException {
        // 模拟获取锁失败
        when(rLock.tryLock(eq(3L), eq(10L), eq(TimeUnit.SECONDS))).thenReturn(false);
        // 模拟当前线程没有持有锁
        when(rLock.isHeldByCurrentThread()).thenReturn(false);

        boolean result = orderService.redeemPoints(1001L, 500);

        assertFalse(result, "应该返回false，表示兑换失败，因为锁被占用");
        verify(rLock, never()).unlock();
    }

    @Test
    public void testRedeemPoints_Interrupted() throws InterruptedException {
        // 模拟中断异常
        when(rLock.tryLock(eq(3L), eq(10L), eq(TimeUnit.SECONDS))).thenThrow(new InterruptedException());
        when(rLock.isHeldByCurrentThread()).thenReturn(false);

        try {
            orderService.redeemPoints(1001L, 500);
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("系统繁忙"));
        }
        
        verify(rLock, never()).unlock();
    }
}
