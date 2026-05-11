import sys
import os

files = [
    "/workspace/generate_code.py",
    "/workspace/points-redemption/README.md",
    "/workspace/points-redemption/pom.xml",
    "/workspace/points-redemption/src/main/java/com/dlm/points/PointsRedemptionApplication.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/config/RedissonConfig.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/AttachmentFileController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverEcardInventoryController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverEcardInventoryLogController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverEcardReceiveRecordController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverPointsAccountController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverPointsBalanceController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverPointsFreezeController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverPointsGoodsController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverPointsRedemptionOrderController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverPointsRedemptionOrderItemController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/controller/DriverPointsTransactionController.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/AttachmentFile.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverEcardInventory.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverEcardInventoryLog.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverEcardReceiveRecord.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverPointsAccount.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverPointsBalance.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverPointsFreeze.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverPointsGoods.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverPointsRedemptionOrder.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverPointsRedemptionOrderItem.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/entity/DriverPointsTransaction.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/AttachmentFileMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverEcardInventoryLogMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverEcardInventoryMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverEcardReceiveRecordMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverPointsAccountMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverPointsBalanceMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverPointsFreezeMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverPointsGoodsMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverPointsRedemptionOrderItemMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverPointsRedemptionOrderMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/mapper/DriverPointsTransactionMapper.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IAttachmentFileService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverEcardInventoryLogService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverEcardInventoryService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverEcardReceiveRecordService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverPointsAccountService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverPointsBalanceService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverPointsFreezeService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverPointsGoodsService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverPointsRedemptionOrderItemService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverPointsRedemptionOrderService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/IDriverPointsTransactionService.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/AttachmentFileServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverEcardInventoryLogServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverEcardInventoryServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverEcardReceiveRecordServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverPointsAccountServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverPointsBalanceServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverPointsFreezeServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverPointsGoodsServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverPointsRedemptionOrderItemServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverPointsRedemptionOrderServiceImpl.java",
    "/workspace/points-redemption/src/main/java/com/dlm/points/service/impl/DriverPointsTransactionServiceImpl.java",
    "/workspace/points-redemption/src/main/resources/application.yml"
]

print("## 表格")
for f in files:
    rel_path = os.path.relpath(f, "/workspace")
    if "generate_code.py" in rel_path:
        desc = "- 添加了用于生成后端基础代码的 Python 脚本"
    elif "README.md" in rel_path:
        desc = "- 初始化项目说明文档"
    elif "pom.xml" in rel_path:
        desc = "- 添加项目 Maven 依赖配置"
    elif "Application.java" in rel_path:
        desc = "- 添加 Spring Boot 项目主启动类"
    elif "RedissonConfig.java" in rel_path:
        desc = "- 添加 Redisson 客户端配置，用于 Redis 交互"
    elif "controller" in rel_path:
        name = os.path.basename(rel_path).replace("Controller.java", "")
        desc = f"- 创建 {name} 的 REST API 控制器接口"
    elif "entity" in rel_path:
        name = os.path.basename(rel_path).replace(".java", "")
        desc = f"- 创建 {name} 的数据库实体类模型"
    elif "mapper" in rel_path:
        name = os.path.basename(rel_path).replace("Mapper.java", "")
        desc = f"- 创建 {name} 的 MyBatis Mapper 接口，用于数据库操作"
    elif "service/impl" in rel_path:
        name = os.path.basename(rel_path).replace("ServiceImpl.java", "")
        desc = f"- 创建 {name} 的服务层实现类"
    elif "service" in rel_path:
        name = os.path.basename(rel_path).replace("Service.java", "").replace("I", "", 1)
        desc = f"- 创建 {name} 的服务层接口"
    elif "application.yml" in rel_path:
        desc = "- 添加 Spring Boot 应用的配置文件"
    else:
        desc = "- 新增文件"
    print(f"| {rel_path} | {desc} |")
