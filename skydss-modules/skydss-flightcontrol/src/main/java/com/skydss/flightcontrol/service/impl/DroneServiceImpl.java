package com.skydss.flightcontrol.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.skydss.flightcontrol.common.client.HttpClients;
import com.skydss.flightcontrol.constant.DeviceUrlConst;
import com.skydss.flightcontrol.domain.request.DroneRequest;
import com.skydss.flightcontrol.service.IDroneService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class DroneServiceImpl implements IDroneService {

    @Autowired
    private HttpClients httpClients;

    @Value("${flightControl.api.baseUrl:}") // 从配置文件获取基础地址
    private String baseUrl;

    @Override
    public String takeOff(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_TAKE_OFF)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("takeOff result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String advise(String sn, String longitude, String latitude, Integer absoluteHeight, Integer relativeHeight) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_ADVISE)
                .queryParam("sn", sn)
                .queryParam("longitude", longitude)
                .queryParam("latitude", latitude)
                .queryParam("absoluteHeight", absoluteHeight)
                .queryParam("relativeHeight", relativeHeight)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("advise result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String pause(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_PAUSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("pause result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String recover(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_RECOVER)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("recover result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String returnHome(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_RETURN_HOME)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("returnHome result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String returnHomeCancel(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_RETURN_HOME_CANCEL)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("returnHomeCancel result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String powerFly(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_POWER_FLY)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("powerFly result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String powerLoad(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_POWER_LOAD)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("powerLoad result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String enterDirection(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_ENTER_DIRECTION)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("enterDirection result: {}", result);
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
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_EXIT_DIRECTION)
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

    @Override
    public String direction(DroneRequest request, String ipAddr) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_DIRECTION)
                .toUriString();
        String data = JSONObject.from(request).toJSONString();

        Map<String, String> headers = new HashMap<>();
        headers.put("X-Forwarded-For", ipAddr);
        String result = httpClients.httpPost(url, data, headers);
        log.info("direction result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String urgentStop(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DRONE_URGENT_STOP)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("urgentStop result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }
}
