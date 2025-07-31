package com.skydss.dataaccessplatform.flision.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccessplatform.common.util.TokenManager;
import com.skydss.dataaccessplatform.flision.dao.FlisionDroneMapper;
import com.skydss.dataaccessplatform.flision.dto.FlisionDroneQuery;
import com.skydss.dataaccessplatform.flision.dto.FlisionDroneResponse;
import com.skydss.dataaccessplatform.flision.entity.FlisionDrone;
import com.skydss.dataaccessplatform.flision.service.IFlisionDroneService;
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
public class FlisionDroneServiceImpl extends ServiceImpl<FlisionDroneMapper, FlisionDrone> implements IFlisionDroneService {

    @Autowired
    private FlisionDroneMapper flisionDroneMapper;
    @Value("${token.authUrl}")
    private String authUrl;
    @Value("${token.username}")
    private String username;
    @Value("${token.password}")
    private String password;

    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public List<FlisionDrone> getFlisionDronesPage(FlisionDroneQuery query) {

        List<FlisionDrone> flisionDrones = new ArrayList<>();
        String token = "";
        try {
            TokenManager tokenManager = new TokenManager(authUrl, authUrl, username, password);
            token = tokenManager.getToken();

            String url = authUrl + "/api/v2/workspace/flision/platform/cdji/device/drone/search";
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet authGet = new HttpGet(url);
            authGet.setHeader("Content-type", "application/json");
            authGet.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = httpClient.execute(authGet);
            String responseBody = EntityUtils.toString(response.getEntity());
            FlisionDroneResponse result = objectMapper.readValue(responseBody, FlisionDroneResponse.class);
            flisionDrones = result.getData().getContent();
            AsyncSaveOrUpdateFlisionDrones(flisionDrones);

            log.info("获取数据成功");

        } catch (Exception e) {
            log.error("获取token失败", e);
        }

        return flisionDrones;
    }

    @Async
    public void AsyncSaveOrUpdateFlisionDrones(List<FlisionDrone> flisionDrones) {
        //先删除所有数据
        flisionDroneMapper.deleteAll();
        //批量插入数据
        flisionDrones.forEach(flisionDrone -> flisionDroneMapper.insert(flisionDrone));
    }

}