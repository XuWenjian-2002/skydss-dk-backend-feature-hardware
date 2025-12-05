package com.skydss.flightcontrol.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.skydss.flightcontrol.common.client.HttpClients;
import com.skydss.flightcontrol.constant.DeviceUrlConst;
import com.skydss.flightcontrol.domain.request.MegaphoneRequest;
import com.skydss.flightcontrol.service.IMegaphoneService;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Objects;

@Slf4j
@Service
public class MegaphoneServiceImpl implements IMegaphoneService {

    @Autowired
    private HttpClients httpClients;

    @Value("${flightControl.api.baseUrl:}") // 从配置文件获取基础地址
    private String baseUrl;

    @Override
    public String shout(MegaphoneRequest request) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.MEGA_SHOUT)
                .toUriString();
        String data = JSONObject.from(request).toJSONString();

        String result = httpClients.httpPost(url, data, null);
        log.info("shout result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String replay(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.MEGA_REPLAY)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("replay result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String stop(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.MEGA_STOP)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("stop result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String mode(String sn, Boolean mode) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.MEGA_MODE)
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
    public String volume(String sn, Integer volume) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.MEGA_VOLUME)
                .queryParam("sn", sn)
                .queryParam("volume", volume)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("volume result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            return jsonObj.getString("msg");
        } else {
            return "请求报错";
        }
    }

    @Override
    public String audio(String sn, MultipartFile audio) {
        try {
            String url = UriComponentsBuilder
                    .fromHttpUrl(baseUrl + DeviceUrlConst.MEGA_AUDIO)
                    .toUriString();
            // 创建multipart请求体
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);
            // 添加SN参数
            builder.addTextBody("sn", sn, ContentType.TEXT_PLAIN);
            builder.addBinaryBody("audio", audio.getBytes(), ContentType.MULTIPART_FORM_DATA, audio.getOriginalFilename());
            HttpEntity data = builder.build();
            String result = httpClients.httpPostMultipart(url, data);
            log.info("audio result: {}", result);
            if (Objects.nonNull(result) && !result.isEmpty()) {
                JSONObject jsonObj = JSON.parseObject(result);
                return jsonObj.getString("msg");
            } else {
                return "请求报错";
            }
        } catch (Exception e) {
            log.error("audio error:{}", e.getMessage());
            e.printStackTrace();
        }
        return "流处理报错";
    }
}