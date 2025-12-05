package com.skydss.flightcontrol.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.skydss.flightcontrol.common.client.HttpClients;
import com.skydss.flightcontrol.constant.DeviceUrlConst;
import com.skydss.flightcontrol.domain.vo.CameraVO;
import com.skydss.flightcontrol.service.ICameraService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Objects;

@Slf4j
@Service
public class CameraServiceImpl implements ICameraService {

    @Autowired
    private HttpClients httpClients;

    @Value("${flightControl.api.baseUrl:}")
    private String baseUrl;

    @Override
    public String mode(String sn, Integer mode) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.CAMERA_MODE)
                .queryParam("sn", sn)
                .queryParam("mode", mode)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("mode result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String photos(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.CAMERA_PHOTOS)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("photos result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String videoStart(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.CAMERA_VIDEO_START)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("videoStart result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String videoStop(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.CAMERA_VIDEO_STOP)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("videoStop result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String zoom(String sn, Integer zoom) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.CAMERA_ZOOM)
                .queryParam("sn", sn)
                .queryParam("zoom", zoom)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("zoom result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String clarity(String sn, Integer clarity) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.CAMERA_CLARITY)
                .queryParam("sn", sn)
                .queryParam("clarity", clarity)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("clarity result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String lens(String sn, String type) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.CAMERA_LENS)
                .queryParam("sn", sn)
                .queryParam("type", type)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("lens result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public CameraVO getInfo(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.CAMERA_INFO)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("getInfo result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            if (jsonObj.getInteger("code") == 200) {
                return jsonObj.getObject("data", CameraVO.class);
            }
        }
        return null;
    }
}