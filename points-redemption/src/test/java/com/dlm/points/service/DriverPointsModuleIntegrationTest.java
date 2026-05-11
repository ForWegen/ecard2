package com.dlm.points.service;

import com.dlm.points.common.BusinessException;
import com.dlm.points.common.ErrorCode;
import com.dlm.points.dto.request.PointsGrantRequest;
import com.dlm.points.dto.request.PointsRedeemRequest;
import com.dlm.points.dto.response.DriverPointsAccountSummaryResponse;
import com.dlm.points.entity.DriverPointsRedemptionOrder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 积分模块集成测试，覆盖发放、余额、兑换、电子卡发放闭环。
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(
        statements = {
                "CREATE TABLE IF NOT EXISTS dlm_driver_points_account (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "driver_id BIGINT NOT NULL, " +
                        "total_points INT NOT NULL, " +
                        "freeze_points INT NOT NULL DEFAULT 0, " +
                        "last_change_time TIMESTAMP NULL, " +
                        "last_change_timestamp BIGINT NULL, " +
                        "create_by BIGINT NULL, " +
                        "create_by_name VARCHAR(64) NULL, " +
                        "update_by BIGINT NULL, " +
                        "update_by_name VARCHAR(64) NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_points_balance (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "driver_id BIGINT NOT NULL, " +
                        "transaction_no VARCHAR(64) NULL, " +
                        "source_id VARCHAR(64) NULL, " +
                        "total_points DECIMAL(18,2) NOT NULL, " +
                        "used_points DECIMAL(18,2) NOT NULL, " +
                        "remain_points DECIMAL(18,2) NOT NULL, " +
                        "expire_time TIMESTAMP NULL, " +
                        "expire_timestamp BIGINT NULL, " +
                        "status INT NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_points_freeze (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "order_no VARCHAR(64) NOT NULL, " +
                        "driver_id BIGINT NOT NULL, " +
                        "freeze_type INT NULL, " +
                        "start_points DECIMAL(18,2) NULL, " +
                        "points DECIMAL(18,2) NULL, " +
                        "end_points DECIMAL(18,2) NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_points_transaction (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "transaction_no VARCHAR(64) NOT NULL, " +
                        "driver_id BIGINT NOT NULL, " +
                        "transaction_type INT NULL, " +
                        "points_source INT NULL, " +
                        "source_id VARCHAR(64) NULL, " +
                        "points_change DECIMAL(18,2) NULL, " +
                        "before_points DECIMAL(18,2) NULL, " +
                        "after_points DECIMAL(18,2) NULL, " +
                        "expire_time TIMESTAMP NULL, " +
                        "expire_timestamp BIGINT NULL, " +
                        "delivery_date DATE NULL, " +
                        "total_delivery INT NULL, " +
                        "valid_delivery INT NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_points_goods (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "goods_no VARCHAR(64) NULL, " +
                        "goods_name VARCHAR(128) NULL, " +
                        "goods_name_en VARCHAR(128) NULL, " +
                        "goods_name_es VARCHAR(128) NULL, " +
                        "goods_status INT NULL, " +
                        "goods_type INT NULL, " +
                        "points_price INT NULL, " +
                        "ecard_type INT NULL, " +
                        "ecard_face_value DECIMAL(18,2) NULL, " +
                        "goods_detail VARCHAR(255) NULL, " +
                        "goods_detail_en VARCHAR(255) NULL, " +
                        "goods_detail_es VARCHAR(255) NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_ecard_inventory (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "card_number VARCHAR(64) NULL, " +
                        "card_pin VARCHAR(64) NULL, " +
                        "amount DECIMAL(18,2) NULL, " +
                        "currency VARCHAR(16) NULL, " +
                        "type INT NULL, " +
                        "status INT NULL, " +
                        "distribute_time TIMESTAMP NULL, " +
                        "receive_time TIMESTAMP NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_ecard_inventory_log (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "driver_ecard_inventory_id BIGINT NULL, " +
                        "type INT NULL, " +
                        "content VARCHAR(255) NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_ecard_receive_record (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "driver_ecard_inventory_id BIGINT NULL, " +
                        "driver_id BIGINT NOT NULL, " +
                        "driver_name VARCHAR(64) NULL, " +
                        "regional_id BIGINT NULL, " +
                        "regional_name VARCHAR(64) NULL, " +
                        "reward_type INT NULL, " +
                        "receive_email VARCHAR(128) NULL, " +
                        "status INT NULL, " +
                        "expired_time TIMESTAMP NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_points_redemption_order (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "order_no VARCHAR(64) NOT NULL, " +
                        "transaction_no VARCHAR(64) NULL, " +
                        "ecard_inventory_id VARCHAR(64) NULL, " +
                        "driver_id BIGINT NOT NULL, " +
                        "driver_name VARCHAR(64) NULL, " +
                        "site_id BIGINT NULL, " +
                        "site_name VARCHAR(64) NULL, " +
                        "fleet_id BIGINT NULL, " +
                        "fleet_name VARCHAR(64) NULL, " +
                        "flow_status INT NULL, " +
                        "order_status INT NULL, " +
                        "total_points DECIMAL(18,2) NULL, " +
                        "order_create_time TIMESTAMP NULL, " +
                        "order_create_timestamp BIGINT NULL, " +
                        "points_deduct_time TIMESTAMP NULL, " +
                        "points_deduct_timestamp BIGINT NULL, " +
                        "redeem_complete_time TIMESTAMP NULL, " +
                        "redeem_complete_timestamp BIGINT NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "CREATE TABLE IF NOT EXISTS dlm_driver_points_redemption_order_item (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                        "order_no VARCHAR(64) NOT NULL, " +
                        "goods_no VARCHAR(64) NULL, " +
                        "goods_name VARCHAR(128) NULL, " +
                        "goods_name_en VARCHAR(128) NULL, " +
                        "goods_name_es VARCHAR(128) NULL, " +
                        "goods_type INT NULL, " +
                        "ecard_type INT NULL, " +
                        "ecard_face_value DECIMAL(18,2) NULL, " +
                        "quantity INT NULL, " +
                        "points_per_unit DECIMAL(18,2) NULL, " +
                        "subtotal_points DECIMAL(18,2) NULL, " +
                        "create_time TIMESTAMP NULL, " +
                        "update_time TIMESTAMP NULL, " +
                        "del_flag INT NOT NULL DEFAULT 0" +
                        ")",
                "DELETE FROM dlm_driver_points_redemption_order_item",
                "DELETE FROM dlm_driver_points_redemption_order",
                "DELETE FROM dlm_driver_ecard_receive_record",
                "DELETE FROM dlm_driver_ecard_inventory_log",
                "DELETE FROM dlm_driver_ecard_inventory",
                "DELETE FROM dlm_driver_points_goods",
                "DELETE FROM dlm_driver_points_transaction",
                "DELETE FROM dlm_driver_points_freeze",
                "DELETE FROM dlm_driver_points_balance",
                "DELETE FROM dlm_driver_points_account",
                "INSERT INTO dlm_driver_points_goods " +
                        "(id, goods_no, goods_name, goods_status, goods_type, points_price, ecard_type, ecard_face_value, del_flag) " +
                        "VALUES (10001, 'G10001', 'Amazon 25', 1, 1, 400, 1, 25.00, 0)",
                "INSERT INTO dlm_driver_ecard_inventory " +
                        "(id, card_number, card_pin, amount, currency, type, status, del_flag) " +
                        "VALUES (20001, 'CARD-001', 'PIN-001', 25.00, 'USD', 1, 1, 0)"
        },
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
        config = @SqlConfig(transactionMode = SqlConfig.TransactionMode.ISOLATED)
)
public class DriverPointsModuleIntegrationTest {

    @Autowired
    private IDriverPointsAccountService driverPointsAccountService;

    @Autowired
    private IDriverPointsRedemptionOrderService driverPointsRedemptionOrderService;

    @Autowired
    private IDriverPointsBalanceService driverPointsBalanceService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void testGrantAndRedeemFlow() {
        PointsGrantRequest grantRequest = new PointsGrantRequest();
        grantRequest.setDriverId(9101L);
        grantRequest.setPoints(1000);
        grantRequest.setSourceId("grant-9101");

        driverPointsAccountService.grantPoints(grantRequest);

        DriverPointsAccountSummaryResponse summary = driverPointsAccountService.getAccountSummary(9101L);
        assertNotNull(summary, "发放后应存在积分账户摘要");
        assertEquals(Integer.valueOf(1000), summary.getTotalPoints(), "发放后总积分应为 1000");
        assertEquals(Integer.valueOf(1000), summary.getAvailablePoints(), "发放后可用积分应为 1000");
        assertEquals(new BigDecimal("1000.00"), summary.getBalanceRemainPoints(), "余额台账应同步累计 1000");

        PointsRedeemRequest redeemRequest = new PointsRedeemRequest();
        redeemRequest.setDriverId(9101L);
        redeemRequest.setDriverName("tester");
        redeemRequest.setGoodsId(10001L);
        redeemRequest.setRegionalId(1L);
        redeemRequest.setRegionalName("CN");
        redeemRequest.setReceiveEmail("tester@example.com");

        DriverPointsRedemptionOrder order = driverPointsRedemptionOrderService.createRedemptionOrder(redeemRequest);

        assertNotNull(order, "兑换成功后应返回订单");
        assertEquals(Integer.valueOf(600), queryForInt("SELECT total_points FROM dlm_driver_points_account WHERE driver_id = 9101"), "兑换后总积分应扣减为 600");
        assertEquals(Integer.valueOf(0), queryForInt("SELECT freeze_points FROM dlm_driver_points_account WHERE driver_id = 9101"), "兑换完成后冻结积分应归零");
        assertEquals(new BigDecimal("600.00"), queryForDecimal("SELECT remain_points FROM dlm_driver_points_balance WHERE driver_id = 9101"), "余额台账应剩余 600");
        assertEquals(new BigDecimal("400.00"), queryForDecimal("SELECT used_points FROM dlm_driver_points_balance WHERE driver_id = 9101"), "余额台账应累计消耗 400");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_redemption_order WHERE driver_id = 9101"), "应生成一笔兑换订单");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_redemption_order_item WHERE order_no = '" + order.getOrderNo() + "'"), "应生成一笔订单明细");
        assertEquals(Integer.valueOf(2), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_transaction WHERE driver_id = 9101"), "应生成发放和兑换两笔流水");
        assertEquals(Integer.valueOf(2), queryForInt("SELECT status FROM dlm_driver_ecard_inventory WHERE id = 20001"), "电子卡库存应标记为已分配");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_ecard_receive_record WHERE driver_id = 9101"), "应生成一笔电子卡领取记录");
    }

    @Test
    public void testExpireBalanceFlow() {
        PointsGrantRequest grantRequest = new PointsGrantRequest();
        grantRequest.setDriverId(9201L);
        grantRequest.setPoints(200);
        grantRequest.setSourceId("grant-expire-9201");
        grantRequest.setExpireTimestamp(System.currentTimeMillis() - 60_000L);

        driverPointsAccountService.grantPoints(grantRequest);

        int expiredCount = driverPointsBalanceService.expireBalances();

        assertEquals(1, expiredCount, "应处理一笔已过期余额");
        assertEquals(Integer.valueOf(0), queryForInt("SELECT total_points FROM dlm_driver_points_account WHERE driver_id = 9201"), "过期后总积分应扣减为 0");
        assertEquals(new BigDecimal("0.00"), queryForDecimal("SELECT remain_points FROM dlm_driver_points_balance WHERE driver_id = 9201"), "过期后余额应归零");
        assertEquals(Integer.valueOf(3), queryForInt("SELECT status FROM dlm_driver_points_balance WHERE driver_id = 9201"), "余额状态应标记为已过期");
        assertEquals(Integer.valueOf(2), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_transaction WHERE driver_id = 9201"), "应生成发放和过期两笔流水");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_transaction WHERE driver_id = 9201 AND transaction_type = 3"), "应生成一笔过期流水");
    }

    @Test
    public void testRedeemAfterTenGrantsFlow() {
        Long driverId = 9301L;
        for (int i = 1; i <= 10; i++) {
            PointsGrantRequest grantRequest = new PointsGrantRequest();
            grantRequest.setDriverId(driverId);
            grantRequest.setPoints(100);
            grantRequest.setSourceId("grant-9301-" + i);
            driverPointsAccountService.grantPoints(grantRequest);
        }

        DriverPointsAccountSummaryResponse summary = driverPointsAccountService.getAccountSummary(driverId);
        assertNotNull(summary, "多次发放后应存在积分账户摘要");
        assertEquals(Integer.valueOf(1000), summary.getTotalPoints(), "10 次发放后总积分应为 1000");
        assertEquals(Integer.valueOf(1000), summary.getAvailablePoints(), "10 次发放后可用积分应为 1000");
        assertEquals(new BigDecimal("1000.00"), queryForDecimal("SELECT COALESCE(SUM(remain_points), 0) FROM dlm_driver_points_balance WHERE driver_id = 9301"), "余额台账应累计剩余 1000");

        PointsRedeemRequest redeemRequest = new PointsRedeemRequest();
        redeemRequest.setDriverId(driverId);
        redeemRequest.setDriverName("tester");
        redeemRequest.setGoodsId(10001L);
        redeemRequest.setRegionalId(1L);
        redeemRequest.setRegionalName("CN");
        redeemRequest.setReceiveEmail("tester@example.com");

        DriverPointsRedemptionOrder order = driverPointsRedemptionOrderService.createRedemptionOrder(redeemRequest);

        assertNotNull(order, "兑换成功后应返回订单");
        assertEquals(Integer.valueOf(600), queryForInt("SELECT total_points FROM dlm_driver_points_account WHERE driver_id = 9301"), "兑换后总积分应扣减为 600");
        assertEquals(Integer.valueOf(0), queryForInt("SELECT freeze_points FROM dlm_driver_points_account WHERE driver_id = 9301"), "兑换完成后冻结积分应归零");
        assertEquals(new BigDecimal("600.00"), queryForDecimal("SELECT COALESCE(SUM(remain_points), 0) FROM dlm_driver_points_balance WHERE driver_id = 9301"), "多笔余额台账兑换后应累计剩余 600");
        assertEquals(new BigDecimal("400.00"), queryForDecimal("SELECT COALESCE(SUM(used_points), 0) FROM dlm_driver_points_balance WHERE driver_id = 9301"), "多笔余额台账应累计消耗 400");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_redemption_order WHERE driver_id = 9301"), "应生成一笔兑换订单");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_redemption_order_item WHERE order_no = '" + order.getOrderNo() + "'"), "应生成一笔订单明细");
        assertEquals(Integer.valueOf(11), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_transaction WHERE driver_id = 9301"), "应生成 10 笔发放流水和 1 笔兑换流水");
        assertEquals(Integer.valueOf(4), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_balance WHERE driver_id = 9301 AND remain_points = 0"), "应有 4 笔余额被完全消耗");
        assertEquals(Integer.valueOf(6), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_balance WHERE driver_id = 9301 AND remain_points = 100"), "应有 6 笔余额保持未消耗");
        assertEquals(Integer.valueOf(2), queryForInt("SELECT status FROM dlm_driver_ecard_inventory WHERE id = 20001"), "电子卡库存应标记为已分配");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_ecard_receive_record WHERE driver_id = 9301"), "应生成一笔电子卡领取记录");
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void testConcurrentRedeemShouldNotOverdrawPoints() throws Exception {
        Long driverId = 9401L;
        jdbcTemplate.update("INSERT INTO dlm_driver_ecard_inventory " +
                "(id, card_number, card_pin, amount, currency, type, status, del_flag) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                20002L, "CARD-002", "PIN-002", new BigDecimal("25.00"), "USD", 1, 1, 0);

        PointsGrantRequest grantRequest = new PointsGrantRequest();
        grantRequest.setDriverId(driverId);
        grantRequest.setPoints(400);
        grantRequest.setSourceId("grant-concurrent-9401");
        driverPointsAccountService.grantPoints(grantRequest);

        ExecutorService executorService = Executors.newFixedThreadPool(2);
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(2);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger insufficientPointsCount = new AtomicInteger();
        AtomicInteger unexpectedFailureCount = new AtomicInteger();

        try {
            for (int i = 0; i < 2; i++) {
                executorService.submit(() -> {
                    readyLatch.countDown();
                    try {
                        if (!startLatch.await(5, TimeUnit.SECONDS)) {
                            unexpectedFailureCount.incrementAndGet();
                            return;
                        }
                        driverPointsRedemptionOrderService.createRedemptionOrder(buildRedeemRequest(driverId));
                        successCount.incrementAndGet();
                    } catch (BusinessException ex) {
                        if (ErrorCode.INSUFFICIENT_POINTS.equals(ex.getErrorCode())) {
                            insufficientPointsCount.incrementAndGet();
                        } else {
                            unexpectedFailureCount.incrementAndGet();
                        }
                    } catch (Throwable ex) {
                        unexpectedFailureCount.incrementAndGet();
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            assertTrue(readyLatch.await(5, TimeUnit.SECONDS), "并发任务应在规定时间内就绪");
            startLatch.countDown();
            assertTrue(finishLatch.await(10, TimeUnit.SECONDS), "并发兑换应在超时时间内完成");
        } finally {
            executorService.shutdownNow();
        }

        assertEquals(1, successCount.get(), "并发兑换只能成功 1 次");
        assertEquals(1, insufficientPointsCount.get(), "并发兑换应有 1 次因积分不足失败");
        assertEquals(0, unexpectedFailureCount.get(), "不应出现非预期异常");
        assertEquals(Integer.valueOf(0), queryForInt("SELECT total_points FROM dlm_driver_points_account WHERE driver_id = 9401"), "并发兑换后总积分不应出现超扣");
        assertEquals(Integer.valueOf(0), queryForInt("SELECT freeze_points FROM dlm_driver_points_account WHERE driver_id = 9401"), "并发兑换完成后冻结积分应归零");
        assertEquals(new BigDecimal("0.00"), queryForDecimal("SELECT COALESCE(SUM(remain_points), 0) FROM dlm_driver_points_balance WHERE driver_id = 9401"), "并发兑换后余额台账应被正确扣减");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_redemption_order WHERE driver_id = 9401"), "并发兑换只应生成 1 笔订单");
        assertEquals(Integer.valueOf(2), queryForInt("SELECT COUNT(*) FROM dlm_driver_points_transaction WHERE driver_id = 9401"), "应生成 1 笔发放流水和 1 笔兑换流水");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_ecard_receive_record WHERE driver_id = 9401"), "只应生成 1 笔电子卡领取记录");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_ecard_inventory WHERE status = 2"), "并发兑换只应分配 1 张电子卡");
        assertEquals(Integer.valueOf(1), queryForInt("SELECT COUNT(*) FROM dlm_driver_ecard_inventory WHERE status = 1"), "应保留 1 张未分配电子卡");
    }

    private Integer queryForInt(String sql) {
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    private BigDecimal queryForDecimal(String sql) {
        return jdbcTemplate.queryForObject(sql, BigDecimal.class);
    }

    private PointsRedeemRequest buildRedeemRequest(Long driverId) {
        PointsRedeemRequest redeemRequest = new PointsRedeemRequest();
        redeemRequest.setDriverId(driverId);
        redeemRequest.setDriverName("tester");
        redeemRequest.setGoodsId(10001L);
        redeemRequest.setRegionalId(1L);
        redeemRequest.setRegionalName("CN");
        redeemRequest.setReceiveEmail("tester@example.com");
        return redeemRequest;
    }
}
