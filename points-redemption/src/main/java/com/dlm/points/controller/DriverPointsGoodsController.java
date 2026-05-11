package com.dlm.points.controller;

import com.dlm.points.service.IDriverPointsGoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-points-goods")
public class DriverPointsGoodsController {

    @Autowired
    private IDriverPointsGoodsService service;

}
