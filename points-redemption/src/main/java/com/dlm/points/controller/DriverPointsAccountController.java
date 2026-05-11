package com.dlm.points.controller;

import com.dlm.points.service.IDriverPointsAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-points-account")
public class DriverPointsAccountController {

    @Autowired
    private IDriverPointsAccountService service;

}
