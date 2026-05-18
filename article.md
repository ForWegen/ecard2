# 模块化单体实战：如何优雅地为微服务演进铺路？

在架构设计中，我们经常面临两难的抉择：一开始就上微服务，会导致基础设施极其复杂，运维成本极高；但如果写成传统的“大泥球”单体，未来业务爆发时，拆分微服务又会变成一场灾难。

有没有一种方法，既能享受单体架构极高的本地调用性能和极低的运维成本，又能在未来随时无痛地拆分为微服务？

答案是：**模块化单体（Modular Monolith）**。

本文将基于 Spring Boot 框架，以**“电商下单”**为业务场景，手把手教你落地这套架构，彻底贯彻**“查数据用 API，做通知用 Event”**的黄金法则。

---

## 一、 业务场景与架构困境

假设我们要实现一个电商的“创建订单”核心流程：
1. **前置校验**：需要查用户模块，判断用户账号是否正常；查商品模块，获取最新价格。
2. **核心业务**：在订单库生成订单记录。
3. **后置动作**：通知营销模块给用户加积分，通知消息模块发短信。

**传统大泥球的做法**：
`OrderService` 里面直接注入 `UserRepository` 查用户，或者直接注入 `SmsService` 发短信。代码严重耦合，未来只要短信接口变了，订单代码就得跟着改；一旦需要把“用户服务”独立出去，牵一发而动全身。

**正确姿势：隔离实现层，依赖倒置。**

---

## 二、 工程物理结构设计 (Maven 模块化)

我们需要在项目初期，就利用 Maven/Gradle 进行严格的模块隔离。将每个业务域分为 `api` 和 `core` 两个工程。

```text
ecommerce-system (父工程)
 ├── user-module
 │    ├── user-api   (只含 Interface 和 DTO，绝对不含业务逻辑)
 │    └── user-core  (依赖 user-api，包含 Entity、Mapper 和 Service 实现)
 ├── order-module
 │    ├── order-api  (包含订单相关的 Event 和 DTO)
 │    └── order-core (依赖 order-api 和 user-api)
 └── marketing-module
      └── marketing-core (依赖 order-api)
```
**关键规则**：`order-core` 的 `pom.xml` 中，只能引入 `user-api`，**严禁**引入 `user-core`。

---

## 三、 落地实战 1：强制 API 层分离（同步查询场景）

**适用场景**：订单创建前，必须立刻知道用户状态和商品价格。属于强依赖。

### 1. 定义 API 契约（`user-api` 模块）
在这个模块中，我们只定义纯粹的数据结构和接口。

```java
// user-api: UserDTO.java
public class UserDTO {
    private Long id;
    private Integer status; // 0-正常，1-冻结
    // getters and setters
}

// user-api: UserApi.java
public interface UserApi {
    UserDTO getUserById(Long userId);
}
```

### 2. 复杂入参的设计：Command 与 Query

如果接口的入参非常复杂，**绝对不能**传递多个零散参数或直接传递 Entity（DO），而是应该封装为专门的 `Command`（修改意图）或 `Query`（查询意图）对象。

```java
// product-api 模块中定义
public class CreateProductCommand {
    private String name;
    private BigDecimal price;
    // getters and setters
}

public class ProductPageQuery {
    private Long categoryId;
    private Integer pageNo;
    // getters and setters
}
```

### 3. 实现契约（`user-core` 模块）
`user-core` 负责实现具体的逻辑，它可以连接数据库。

```java
// user-core: UserApiImpl.java
@Service
public class UserApiImpl implements UserApi {
    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDTO getUserById(Long userId) {
        UserEntity entity = userRepository.findById(userId);
        return convertToDTO(entity); 
    }
}
```

### 4. 调用方使用（`order-core` 模块）
订单模块只需要面对接口编程。在当前的单体应用下，Spring Boot 会在同一个 JVM 内将 `UserApiImpl` 自动注入进来。

```java
// order-core: OrderService.java
@Service
public class OrderService {
    
    // 纯本地方法注入，零网络开销
    @Autowired
    private UserApi userApi; 

    public void createOrder(Long userId, Long productId) {
        // 1. 同步获取数据：强一致性校验
        UserDTO user = userApi.getUserById(userId);
        if (user.getStatus() == 1) {
            throw new BizException("用户已冻结，无法下单");
        }
        
        // 2. 核心逻辑：落库...
        System.out.println("订单落库成功！");
    }
}
```

---

## 四、 落地实战 2：引入领域事件（异步解耦场景）

**适用场景**：订单落库后，加积分、发短信。属于弱依赖，不能因为发短信失败导致订单回滚。

### 1. 定义领域事件（`order-api` 模块）
事件代表“过去已经发生的事实”，命名应使用过去时态。

```java
// order-api: OrderCreatedEvent.java
public class OrderCreatedEvent {
    private Long orderId;
    private Long userId;
    private BigDecimal amount;
    // constructor, getters, setters
}
```

### 2. 发布事件（`order-core` 模块）
修改刚才的 `OrderService`，在主业务落库后，抛出事件，实现**“触发后即忘 (Fire-and-Forget)”**。

```java
// order-core: OrderService.java
@Service
public class OrderService {
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Transactional
    public void createOrder(Long userId, Long productId) {
        // ... 落库...
        
        // 发布领域事件
        OrderCreatedEvent event = new OrderCreatedEvent(1001L, userId, new BigDecimal("99.00"));
        eventPublisher.publishEvent(event);
    }
}
```

### 3. 监听事件（`marketing-core` 模块）
营销模块作为独立观察者监听事件，使用 `@Async` 异步处理。

```java
// marketing-core: PointHandler.java
@Component
public class PointHandler {

    @Async 
    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        System.out.println("监听到订单创建，给用户 " + event.getUserId() + " 增加积分...");
    }
}
```

---

## 五、 架构演进：如何低成本切换到微服务？

三年后，公司业务起飞，需要将用户模块拆分为独立微服务。

### 1. 同步 API 的演进 (RPC 替换)
*   **物理分离**：把 `user-core` 独立部署。
*   **代码修改**：`order-core` 中的业务代码**一行都不需要改**。只需将 `@Autowired` 注入改为 RPC 代理。

```java
@FeignClient(name = "user-service")
public interface UserApi {
    @GetMapping("/api/users/{userId}")
    UserDTO getUserById(@PathVariable("userId") Long userId);
    
    // Query 对象自动拼接为 URL 参数
    @GetMapping("/products")
    Page<ProductDTO> listProducts(@SpringQueryMap ProductPageQuery query);
    
    // Command 对象自动转为 Request Body
    @PostMapping("/products")
    Long createProduct(@RequestBody CreateProductCommand command);
}
```

### 2. 异步 Event 的演进 (MQ 替换)
将 `ApplicationEventPublisher` 替换为 `KafkaTemplate`，将 `@EventListener` 替换为 `@KafkaListener`。底层通信瞬间变成跨机器的消息队列发布订阅。

## 六、 总结

在单体阶段预演微服务架构，核心在于**把控边界**。
记住最佳实践口诀：**“查数据用 API，做通知用 Event”**。

通过严格的 Maven 模块隔离、面向接口编程，以及合理使用 Command/Query/DTO 封装参数，我们可以在单体项目中完美模拟微服务的交互模式。既没有早期引入分布式带来的包袱，又在代码基因里注入了无痛演进的血液。