package com.skydss.thirdparty.yukong.service.impl;

import com.skydss.thirdparty.yukong.domain.request.AuthRequest;
import com.skydss.thirdparty.yukong.domain.response.AuthResponse;
import com.skydss.thirdparty.yukong.service.IAuthCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

@Service
public class AuthCacheServiceImpl implements IAuthCacheService {

    private static final Logger logger = LoggerFactory.getLogger(AuthCacheServiceImpl.class);

    private static final String AUTH_URL = "/eapi/auth/getToken";

    private final WebClient webClient;

    public AuthCacheServiceImpl(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    @Cacheable(value = "accessToken", key = "#accessKeyId", unless = "#result == null")
    public AuthResponse getAccessToken(String accessKeyId, String accessKeySecret) {
        long timeStamp = Instant.now().toEpochMilli();
        String encryptStr = md5(accessKeyId + accessKeySecret + timeStamp);

        return webClient.post()
                .uri(AUTH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AuthRequest(accessKeyId, encryptStr, timeStamp))
                .retrieve()
                .bodyToMono(AuthResponse.class)
                .onErrorMap(WebClientResponseException.class, e -> new RuntimeException("鉴权失败", e))
                .block();
    }

    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = String.format("%02x", b);
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.error("MD5 算法不存在", e);
            throw new RuntimeException("MD5算法不存在", e);
        }
    }
}
