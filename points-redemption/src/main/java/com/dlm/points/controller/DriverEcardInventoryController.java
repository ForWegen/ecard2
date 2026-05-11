package com.dlm.points.controller;

import com.dlm.points.service.IDriverEcardInventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-ecard-inventory")
public class DriverEcardInventoryController {

    @Autowired
    private IDriverEcardInventoryService service;

}
