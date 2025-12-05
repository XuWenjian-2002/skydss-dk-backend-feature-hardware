package com.skydss.flightservice.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.flightservice.common.client.HttpClients;
import com.skydss.flightservice.domain.request.DroneAirlineChangeRequest;
import com.skydss.flightservice.service.IFlightControlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static com.skydss.flightservice.constant.RequestPathConst.DRONE_AIRLINE_CHANGE;

@Slf4j
@Service
public class FlightControlServiceImpl implements IFlightControlService {

    @Autowired
    private HttpClients httpClients;

    @Value("${flightControl.api.baseUrl:}") // 从配置文件获取基础地址
    private String baseUrl;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public String droneAirlineChange(DroneAirlineChangeRequest request, String ipAddr) {
        String url = baseUrl + DRONE_AIRLINE_CHANGE;
        try {
            String jsonData = objectMapper.writeValueAsString(request);
            // 创建请求头，将ipAddr放入x-forwarded-for字段
            Map<String, String> headers = new HashMap<>();
            headers.put("X-Forwarded-For", ipAddr);
            String result = httpClients.httpPost(url, jsonData, headers);
            log.info("请求结果：{}", result);
            return result;
        } catch (JsonProcessingException e) {
            log.error("转换请求参数为JSON字符串异常", e);
        }
        return "{\"code\":500,\"msg\":\"转换请求参数为JSON字符串异常\"}";

    }
}
