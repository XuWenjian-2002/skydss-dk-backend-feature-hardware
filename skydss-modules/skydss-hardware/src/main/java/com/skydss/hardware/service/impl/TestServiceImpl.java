package com.skydss.hardware.service.impl;

import com.skydss.hardware.service.ITest;
import org.springframework.stereotype.Service;

@Service
public class TestServiceImpl implements ITest {

    @Override
    public String testfun() {
        return "121212121";
    }
}
