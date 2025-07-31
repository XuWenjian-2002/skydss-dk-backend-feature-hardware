package com.skydss.thirdparty.yukong.service;

import com.skydss.thirdparty.yukong.domain.response.AuthResponse;

public interface IAuthService {
    AuthResponse getAccessToken();
}
