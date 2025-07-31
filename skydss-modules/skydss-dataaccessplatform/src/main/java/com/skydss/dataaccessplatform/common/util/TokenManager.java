package com.skydss.dataaccessplatform.common.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.common.core.utils.StringUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * @author: liyuanmin
 * @Date: 2024-11-20-14:37
 */
public class TokenManager {
    private String token;
    private Instant tokenExpiresAt;
    private final String authUrl;
    private final String refreshUrl;
    private final String username;
    private final String password;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TokenManager(String authUrl, String refreshUrl, String username, String password) {
        this.authUrl = authUrl + "/api/user/login";
        this.refreshUrl = refreshUrl + "/api/user/refreshToken";
        this.username = username;
        this.password = password;
    }

    public String getToken() throws IOException {
        //如果toke为null，获取token
        if (StringUtils.isEmpty(token)) {
            authenticate();
        } else if (Instant.now().isAfter(tokenExpiresAt.minus(1, ChronoUnit.MINUTES))) {
            refreshToken();
        }
        return token;
    }

    private void refreshToken() throws IOException {
        // Implement token refresh logic
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost refreshPost = new HttpPost(refreshUrl);
        refreshPost.setHeader("Content-type", "application/json");

        // Assuming the refresh token is embedded in the initial token response
        // In a real-world scenario, you might need to persist and retrieve it separately
        String refreshRequestBody = "{\"refresh_token\":\""+ token + "\"}";
        StringEntity entity = new StringEntity(refreshRequestBody);
        refreshPost.setEntity(entity);

        try (CloseableHttpResponse response = httpClient.execute(refreshPost)) {
            String responseBody = EntityUtils.toString(response.getEntity());
            TokenResponse tokenResponse = objectMapper.readValue(responseBody, TokenResponse.class);
            this.token = tokenResponse.getData().getToken();
            this.tokenExpiresAt = Instant.now().plusSeconds(tokenResponse.getData().getExpiresIn());
        }
    }

    // Method to get the initial token (called once during startup or as needed)
    public void authenticate() throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost authPost = new HttpPost(authUrl);
        authPost.setHeader("Content-type", "application/json");

        String authRequestBody = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        StringEntity entity = new StringEntity(authRequestBody);
        authPost.setEntity(entity);

        try (CloseableHttpResponse response = httpClient.execute(authPost)) {
            String responseBody = EntityUtils.toString(response.getEntity());
            TokenResponse tokenResponse = objectMapper.readValue(responseBody, TokenResponse.class);
            this.token = tokenResponse.getData().getToken();
            this.tokenExpiresAt = Instant.now().plusSeconds(tokenResponse.getData().getExpiresIn());
        }
    }

    // Inner class to hold token response
    private static class TokenResponse {
             private int code;
             private TokenData data;

             // Getter and Setter methods
             public int getCode() {
                 return code;
             }

             public void setCode(int code) {
                 this.code = code;
             }

             public TokenData getData() {
                 return data;
             }

             public void setData(TokenData data) {
                 this.data = data;
             }
         }

         public static class TokenData {
             private String token;
             private int expiresIn;
             private String refreshToken;

             // Getter and Setter methods
             public String getToken() {
                 return token;
             }

             public void setToken(String token) {
                 this.token = token;
             }

             public int getExpiresIn() {
                 return expiresIn;
             }

             public void setExpiresIn(int expiresIn) {
                 this.expiresIn = expiresIn;
             }

             public String getRefreshToken() {
                 return refreshToken;
             }

             public void setRefreshToken(String refreshToken) {
                 this.refreshToken = refreshToken;
             }
         }
}
