package com.dlm.points.controller;

import com.dlm.points.service.IDriverEcardInventoryLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-ecard-inventory-log")
public class DriverEcardInventoryLogController {

    @Autowired
    private IDriverEcardInventoryLogService service;

}
