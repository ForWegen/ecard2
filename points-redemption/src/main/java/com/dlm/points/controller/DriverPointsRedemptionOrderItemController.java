package com.dlm.points.controller;

import com.dlm.points.service.IDriverPointsRedemptionOrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-points-redemption-order-item")
public class DriverPointsRedemptionOrderItemController {

    @Autowired
    private IDriverPointsRedemptionOrderItemService service;

}
