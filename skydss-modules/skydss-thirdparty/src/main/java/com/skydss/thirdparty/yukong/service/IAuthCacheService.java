package com.skydss.thirdparty.yukong.service;

import com.skydss.thirdparty.yukong.domain.response.AuthResponse;

public interface IAuthCacheService {
    AuthResponse getAccessToken(String accessKeyId, String accessKeySecret);
}
