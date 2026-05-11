package com.dlm.points.controller;

import com.dlm.points.service.IDriverPointsBalanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-points-balance")
public class DriverPointsBalanceController {

    @Autowired
    private IDriverPointsBalanceService service;

}
