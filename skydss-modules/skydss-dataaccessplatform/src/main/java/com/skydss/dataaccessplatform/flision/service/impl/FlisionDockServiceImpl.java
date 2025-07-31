package com.skydss.dataaccessplatform.flision.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccessplatform.common.util.TokenManager;
import com.skydss.dataaccessplatform.flision.dao.FlisionDockMapper;
import com.skydss.dataaccessplatform.flision.dto.FlisionDockQuery;
import com.skydss.dataaccessplatform.flision.dto.FlisionDockResponse;
import com.skydss.dataaccessplatform.flision.entity.FlisionDock;
import com.skydss.dataaccessplatform.flision.service.IFlisionDockService;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 1
 *
 * @author yjh 
 * @since 2024-11-20
 */
@Service
@Slf4j
@Transactional
public class FlisionDockServiceImpl extends ServiceImpl<FlisionDockMapper, FlisionDock> implements IFlisionDockService {

    @Autowired
    private FlisionDockMapper flisionDockMapper;
    @Value("${token.authUrl}")
    private String authUrl;
    @Value("${token.username}")
    private String username;
    @Value("${token.password}")
    private String password;

    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public List<FlisionDock> getFlisionDocksPage(FlisionDockQuery query) {

        List<FlisionDock> flisionDocks = new ArrayList<>();
        String token = "";
        try {
            TokenManager tokenManager = new TokenManager(authUrl, authUrl, username, password);
            token = tokenManager.getToken();

            String url = authUrl + "/api/v2/workspace/flision/platform/cdji/device/dock/search";
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet authGet = new HttpGet(url);
            authGet.setHeader("Content-type", "application/json");
            authGet.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = httpClient.execute(authGet);
            String responseBody = EntityUtils.toString(response.getEntity());
            FlisionDockResponse result = objectMapper.readValue(responseBody, FlisionDockResponse.class);
            flisionDocks = result.getData().getContent();
            AsyncSaveOrUpdateFlisionDocks(flisionDocks);

            log.info("获取数据成功");

        } catch (Exception e) {
            log.error("获取token失败", e);
        }

        return flisionDocks;
    }

    @Async
    public void AsyncSaveOrUpdateFlisionDocks(List<FlisionDock> flisionDocks) {
        //先删除所有数据
        flisionDockMapper.deleteAll();
        //批量插入数据
        flisionDocks.forEach(flisionDock -> flisionDockMapper.insert(flisionDock));
    }

}