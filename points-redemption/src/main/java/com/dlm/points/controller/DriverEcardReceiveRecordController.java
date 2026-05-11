package com.dlm.points.controller;

import com.dlm.points.service.IDriverEcardReceiveRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-ecard-receive-record")
public class DriverEcardReceiveRecordController {

    @Autowired
    private IDriverEcardReceiveRecordService service;

}
