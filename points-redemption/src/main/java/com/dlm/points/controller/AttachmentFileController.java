package com.dlm.points.controller;

import com.dlm.points.service.IAttachmentFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/attachment-file")
public class AttachmentFileController {

    @Autowired
    private IAttachmentFileService service;

}
