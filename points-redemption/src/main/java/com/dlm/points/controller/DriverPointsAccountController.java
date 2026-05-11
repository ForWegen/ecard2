package com.dlm.points.controller;

import com.dlm.points.entity.DriverPointsAccount;
import com.dlm.points.service.IDriverPointsAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver-points-account")
public class DriverPointsAccountController {

    @Autowired
    private IDriverPointsAccountService service;

    @GetMapping("/{id}")
    public ResponseEntity<DriverPointsAccount> getById(@PathVariable("id") Long id) {
        DriverPointsAccount account = service.getById(id);
        if (account == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(account);
    }
}
