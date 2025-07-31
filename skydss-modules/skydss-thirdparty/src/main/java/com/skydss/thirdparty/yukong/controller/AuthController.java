package com.skydss.thirdparty.yukong.controller;

import com.skydss.thirdparty.yukong.domain.response.AuthResponse;
import com.skydss.thirdparty.yukong.service.impl.AuthServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @Autowired
    private AuthServiceImpl authService;

    @GetMapping("/getAccessToken")
    public AuthResponse getAccessToken() {
//        return authService.getAccessToken("testAccessKeyId", "testAccessKeySecret");
        return authService.getAccessToken();
    }
}