package com.dlm.points.service;

import com.dlm.points.service.impl.DriverPointsRedemptionOrderServiceImpl;
import com.dlm.points.mapper.DriverPointsAccountMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DriverPointsRedemptionOrderServiceTest {

    @Mock
    private DriverPointsAccountMapper driverPointsAccountMapper;

    @Mock
    private IDriverPointsGoodsService driverPointsGoodsService;

    @Mock
    private IDriverPointsFreezeService driverPointsFreezeService;

    @Mock
    private IDriverPointsBalanceService driverPointsBalanceService;

    @Mock
    private IDriverPointsTransactionService driverPointsTransactionService;

    @Mock
    private IDriverEcardInventoryService driverEcardInventoryService;

    @Mock
    private IDriverEcardReceiveRecordService driverEcardReceiveRecordService;

    @Mock
    private IDriverEcardInventoryLogService driverEcardInventoryLogService;

    @Mock
    private IDriverPointsRedemptionOrderItemService driverPointsRedemptionOrderItemService;

    @InjectMocks
    private DriverPointsRedemptionOrderServiceImpl orderService;

    @Test
    public void testRedeemPoints_Success() {
        when(driverPointsAccountMapper.deductAvailablePoints(anyLong(), anyInt(), anyLong())).thenReturn(1);

        boolean result = orderService.redeemPoints(1001L, 500);

        assertTrue(result, "应该返回true，表示兑换成功");
        verify(driverPointsAccountMapper, times(1)).deductAvailablePoints(anyLong(), anyInt(), anyLong());
    }

    @Test
    public void testRedeemPoints_InsufficientPoints() {
        when(driverPointsAccountMapper.deductAvailablePoints(anyLong(), anyInt(), anyLong())).thenReturn(0);

        boolean result = orderService.redeemPoints(1001L, 500);

        assertFalse(result, "应该返回false，表示兑换失败，因为可用积分不足或并发扣减失败");
        verify(driverPointsAccountMapper, times(1)).deductAvailablePoints(anyLong(), anyInt(), anyLong());
    }

    @Test
    public void testRedeemPoints_InvalidArgument() {
        assertThrows(IllegalArgumentException.class, () -> orderService.redeemPoints(1001L, 0));

        verify(driverPointsAccountMapper, never()).deductAvailablePoints(anyLong(), anyInt(), anyLong());
    }
}
