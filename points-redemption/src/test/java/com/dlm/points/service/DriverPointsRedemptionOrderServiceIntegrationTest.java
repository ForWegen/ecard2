package com.dlm.points.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 积分兑换集成测试，验证数据库原子扣减与事务回滚行为。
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
                "DELETE FROM dlm_driver_points_account WHERE driver_id = 9001",
                "INSERT INTO dlm_driver_points_account " +
                        "(driver_id, total_points, freeze_points, del_flag, create_time, update_time) " +
                        "VALUES (9001, 1000, 200, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)"
        },
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
        config = @SqlConfig(transactionMode = SqlConfig.TransactionMode.ISOLATED)
)
@Sql(
        statements = "DELETE FROM dlm_driver_points_account WHERE driver_id = 9001",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
        config = @SqlConfig(transactionMode = SqlConfig.TransactionMode.ISOLATED)
)
public class DriverPointsRedemptionOrderServiceIntegrationTest {

    @Autowired
    private IDriverPointsRedemptionOrderService driverPointsRedemptionOrderService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void testRedeemPointsRollback() {
        Integer initialPoints = queryTotalPoints();
        assertEquals(Integer.valueOf(1000), initialPoints, "初始总积分应为 1000");

        boolean result = driverPointsRedemptionOrderService.redeemPoints(9001L, 300);

        assertTrue(result, "可用积分充足时应扣减成功");
        assertEquals(Integer.valueOf(700), queryTotalPoints(), "事务内应看到积分已扣减");

        TestTransaction.flagForRollback();
        TestTransaction.end();

        assertEquals(Integer.valueOf(1000), queryTotalPoints(), "回滚后积分应恢复到初始值");
    }

    private Integer queryTotalPoints() {
        return jdbcTemplate.queryForObject(
                "SELECT total_points FROM dlm_driver_points_account WHERE driver_id = ?",
                Integer.class,
                9001L
        );
    }
}
