package com.skydss.flightcontrol.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.skydss.flightcontrol.common.client.HttpClients;
import com.skydss.flightcontrol.constant.DeviceUrlConst;
import com.skydss.flightcontrol.service.IDockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Objects;

@Slf4j
@Service
public class DockServiceImpl implements IDockService {

    @Autowired
    private HttpClients httpClients;

    @Value("${flightControl.api.baseUrl:}") // 从配置文件获取基础地址
    private String baseUrl;

    @Override
    public String taskStart(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_TASK_START)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("taskStart result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String open(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_OPEN)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("open result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String close(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_CLOSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("close result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String reset(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_RESET)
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
    public String droneOpen(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_DRONE_OPEN)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("droneOpen result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String droneClose(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_DRONE_CLOSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("droneClose result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String chargeOpen(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_CHARGE_OPEN)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("chargeOpen result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String chargeClose(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_CHARGE_CLOSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("chargeClose result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String debugOpen(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_DEBUG_OPEN)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("debugOpen result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String debugClose(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_DEBUG_CLOSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("debugClose result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String lightOpen(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_LIGHT_OPEN)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("lightOpen result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String lightClose(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_LIGHT_CLOSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("lightClose result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String alarmOpen(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_ALARM_OPEN)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("alarmOpen result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String alarmClose(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_ALARM_CLOSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("alarmClose result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String airColdOpen(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_AIR_COLD_OPEN)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("airColdOpen result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String airHotOpen(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_AIR_HOT_CLOSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("airHotOpen result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String airClose(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_AIR_CLOSE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("airClose result: {}", result);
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
                .fromHttpUrl(baseUrl + DeviceUrlConst.DOCK_RETURN_HOME)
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
}
