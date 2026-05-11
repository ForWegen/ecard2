package com.dlm.points;

import com.dlm.points.mapper.DriverPointsAccountMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class PointsRedemptionApplicationTests {

    @Autowired
    private DriverPointsAccountMapper driverPointsAccountMapper;

    @Test
    void contextLoads() {
        // 验证 Spring 上下文是否成功加载，并且 MyBatis Mapper 是否正确注入
        assertNotNull(driverPointsAccountMapper, "Mapper 应该被成功注入");
    }
}
