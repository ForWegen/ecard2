# 司机积分兑换项目 (Driver Points Redemption System)

基于提供的 SQL 表结构生成的 Spring Boot 项目。

## 技术栈
- **框架:** Spring Boot 2.7.15
- **ORM:** MyBatis-Plus 3.5.3.2
- **数据库:** MySQL 8.0
- **分布式锁:** Redisson
- **其他:** Lombok

## 项目结构
- `entity`: 根据 SQL 表结构生成的实体类（包含 JPA 逻辑删除和自动填充注解）
- `mapper`: MyBatis-Plus Mapper 接口
- `service`: 业务逻辑接口及其实现 (`impl` 目录)
- `controller`: 基础的 RESTful API 控制器
- `config`: Redisson 配置等
- `resources/application.yml`: 包含 MySQL、Redis 以及 MyBatis-Plus 基础配置

## 快速启动

1. 确保已安装并启动 MySQL 8.0 以及 Redis 服务。
2. 在 MySQL 中创建对应的数据库 `points_db`，并执行提供的 SQL 建表脚本：
   ```sql
   CREATE DATABASE IF NOT EXISTS points_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
   USE points_db;
   -- 运行建表SQL
   ```
3. 根据您的本地环境修改 `src/main/resources/application.yml` 中的数据库账号密码以及 Redis 配置。
4. 使用 Maven 编译或运行：
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## Redisson 分布式锁示例
在兑换积分或扣减库存等高并发操作中，建议使用 `RedissonClient` 来保证数据一致性。
示例：
```java
@Autowired
private RedissonClient redissonClient;

public void redeemPoints(Long driverId) {
    RLock lock = redissonClient.getLock("redeem_points_lock:" + driverId);
    try {
        // 尝试加锁，最多等待3秒，上锁后10秒自动解锁
        if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
            // 执行扣减积分和兑换业务逻辑
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        // 处理异常
    } finally {
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}
```
