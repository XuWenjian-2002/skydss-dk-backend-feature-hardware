package com.skydss.debugdemo.yukong.controller;
import com.skydss.debugdemo.yukong.AuthRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    // 模拟的 accessKeyId 和 accessKeySecret 的映射，实际应用中应该从数据库或配置文件中获取
    private static final Map<String, String> ACCESS_KEY_MAP = new HashMap<>();
    static {
        ACCESS_KEY_MAP.put("testAccessKeyId", "testAccessKeySecret");
    }

    @PostMapping("/eapi/auth/getToken")
    public Map<String, Object> getToken(@RequestBody AuthRequest request) {
        String accessKeyId = request.getAccessKeyId();
        String encryptStr = request.getEncryptStr();
        long timeStamp = request.getTimeStamp();

        // 验证 accessKeyId 是否存在
        if (!ACCESS_KEY_MAP.containsKey(accessKeyId)) {
            return buildErrorResponse("Invalid accessKeyId");
        }

        String accessKeySecret = ACCESS_KEY_MAP.get(accessKeyId);
        // 重新生成 encryptStr 进行验证
        String expectedEncryptStr = generateEncryptStr(accessKeyId, accessKeySecret, timeStamp);
        if (!encryptStr.equals(expectedEncryptStr)) {
            return buildErrorResponse("Invalid encryptStr");
        }

        // 模拟生成 AccessToken
        String accessToken = generateAccessToken();
        int companyId = 123; // 模拟的 companyId

        Map<String, Object> response = new HashMap<>();
        response.put("companyId", companyId);
        response.put("accessToken", accessToken);
        return response;
    }

    private String generateEncryptStr(String accessKeyId, String accessKeySecret, long timeStamp) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            String input = accessKeyId + accessKeySecret + timeStamp;
            byte[] hashBytes = md.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = String.format("%02x", b);
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }

    private String generateAccessToken() {
        // 简单模拟生成 AccessToken
        return "simulatedAccessToken_" + System.currentTimeMillis();
    }

    private Map<String, Object> buildErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", message);
        return response;
    }
}