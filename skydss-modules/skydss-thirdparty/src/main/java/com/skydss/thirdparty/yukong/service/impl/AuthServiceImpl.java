package com.skydss.thirdparty.yukong.service.impl;

import com.skydss.thirdparty.yukong.config.YukongEapiHttpConfig;
import com.skydss.thirdparty.yukong.domain.response.AuthResponse;
import com.skydss.thirdparty.yukong.service.IAuthCacheService;
import com.skydss.thirdparty.yukong.service.IAuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements IAuthService {

    private final YukongEapiHttpConfig config;
    private final IAuthCacheService authCacheService;

    public AuthServiceImpl(AuthCacheServiceImpl authCacheService, YukongEapiHttpConfig config) {
        this.authCacheService = authCacheService;
        this.config = config;
    }

    @Override
    public AuthResponse getAccessToken() {
        return authCacheService.getAccessToken(config.getAccessKeyId(), config.getAccessKeySecret());
    }

}
