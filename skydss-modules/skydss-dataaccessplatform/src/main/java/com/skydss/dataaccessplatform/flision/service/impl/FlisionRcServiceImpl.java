package com.skydss.dataaccessplatform.flision.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccessplatform.common.util.TokenManager;
import com.skydss.dataaccessplatform.flision.dao.FlisionRcMapper;
import com.skydss.dataaccessplatform.flision.dto.FlisionRcQuery;
import com.skydss.dataaccessplatform.flision.dto.FlisionRcResponse;
import com.skydss.dataaccessplatform.flision.entity.FlisionRc;
import com.skydss.dataaccessplatform.flision.service.IFlisionRcService;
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
public class FlisionRcServiceImpl extends ServiceImpl<FlisionRcMapper, FlisionRc> implements IFlisionRcService {

    @Autowired
    private FlisionRcMapper flisionRcMapper;
    @Value("${token.authUrl}")
    private String authUrl;
    @Value("${token.username}")
    private String username;
    @Value("${token.password}")
    private String password;

    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public List<FlisionRc> getFlisionRcsPage(FlisionRcQuery query) {

        List<FlisionRc> flisionRcs = new ArrayList<>();
        String token = "";
        try {
            TokenManager tokenManager = new TokenManager(authUrl, authUrl, username, password);
            token = tokenManager.getToken();

            String url = authUrl + "/api/v2/workspace/flision/platform/cdji/device/rc/search";
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet authGet = new HttpGet(url);
            authGet.setHeader("Content-type", "application/json");
            authGet.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = httpClient.execute(authGet);
            String responseBody = EntityUtils.toString(response.getEntity());
            FlisionRcResponse result = objectMapper.readValue(responseBody, FlisionRcResponse.class);
            flisionRcs = result.getData().getContent();
            AsyncSaveOrUpdateFlisionRcs(flisionRcs);

            log.info("获取数据成功");

        } catch (Exception e) {
            log.error("获取token失败", e);
        }

        return flisionRcs;
    }

    @Async
    public void AsyncSaveOrUpdateFlisionRcs(List<FlisionRc> flisionRcs) {
        //先删除所有数据
        flisionRcMapper.deleteAll();
        //批量插入数据
        flisionRcs.forEach(flisionRc -> flisionRcMapper.insert(flisionRc));
    }

}