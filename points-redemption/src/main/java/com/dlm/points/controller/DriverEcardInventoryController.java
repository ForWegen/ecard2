package com.dlm.points.controller;

import com.dlm.points.common.ApiResponse;
import com.dlm.points.entity.DriverEcardInventory;
import com.dlm.points.service.IDriverEcardInventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * 电子卡库存接口。
 */
@RestController
@RequestMapping("/driver-ecard-inventory")
public class DriverEcardInventoryController {

    private final IDriverEcardInventoryService service;

    public DriverEcardInventoryController(IDriverEcardInventoryService service) {
        this.service = service;
    }

    /**
     * 查询可用电子卡库存。
     *
     * @param ecardType 电子卡类型
     * @param amount 面值
     * @return 电子卡列表
     */
    @GetMapping("/available")
    public ApiResponse<List<DriverEcardInventory>> listAvailable(@RequestParam(value = "ecardType", required = false) Integer ecardType,
                                                                 @RequestParam(value = "amount", required = false) BigDecimal amount) {
        return ApiResponse.success(service.listAvailableCards(ecardType, amount));
    }
}
