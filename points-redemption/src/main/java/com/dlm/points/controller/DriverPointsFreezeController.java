package com.dlm.points.controller;

import com.dlm.points.service.IDriverPointsFreezeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-points-freeze")
public class DriverPointsFreezeController {

    @Autowired
    private IDriverPointsFreezeService service;

}
