package com.skydss.hardware.controller;

import com.skydss.hardware.service.ITest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Test {

    @Autowired
    private ITest test;

    @GetMapping("/payload/list")
    public String testfun() {
        return test.testfun();
    }
}
