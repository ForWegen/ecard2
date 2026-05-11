package com.dlm.points.controller;

import com.dlm.points.service.IDriverPointsTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-points-transaction")
public class DriverPointsTransactionController {

    @Autowired
    private IDriverPointsTransactionService service;

}
