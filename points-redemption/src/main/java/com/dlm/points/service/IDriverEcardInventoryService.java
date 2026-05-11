package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.entity.DriverEcardInventory;

import java.math.BigDecimal;
import java.util.List;

/**
 * 电子卡库存服务。
 */
public interface IDriverEcardInventoryService extends IService<DriverEcardInventory> {

    /**
     * 分配一张可用电子卡。
     *
     * @param ecardType 电子卡类型
     * @param amount 面值
     * @return 分配到的电子卡
     */
    DriverEcardInventory allocateAvailableCard(Integer ecardType, BigDecimal amount);

    /**
     * 按数量分配可用电子卡。
     *
     * @param ecardType 电子卡类型
     * @param amount 面值
     * @param quantity 需要分配的数量
     * @return 分配到的电子卡列表
     */
    List<DriverEcardInventory> allocateAvailableCards(Integer ecardType, BigDecimal amount, int quantity);

    /**
     * 查询可用电子卡。
     *
     * @param ecardType 电子卡类型
     * @param amount 面值
     * @return 电子卡列表
     */
    List<DriverEcardInventory> listAvailableCards(Integer ecardType, BigDecimal amount);
}
