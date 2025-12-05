package com.skydss.flightcontrol.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.skydss.flightcontrol.common.client.HttpClients;
import com.skydss.flightcontrol.constant.DeviceUrlConst;
import com.skydss.flightcontrol.domain.request.GimbalRequest;
import com.skydss.flightcontrol.service.IGimbalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Objects;

@Slf4j
@Service
public class GimbalServiceImpl implements IGimbalService {

    @Autowired
    private HttpClients httpClients;

    @Value("${flightControl.api.baseUrl:}") // 从配置文件获取基础地址
    private String baseUrl;

    @Override
    public String reset(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.GIMBAL_RESET)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("reset result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String exitDirection(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.GIMBAL_EXIT_DIRECTION)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("exitDirection result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    public String direction(GimbalRequest request) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.GIMBAL_DIRECTION)
                .toUriString();
        String data = JSONObject.from(request).toJSONString();

        String result = httpClients.httpPost(url, data, null);
        log.info("direction result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }
}