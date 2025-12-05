package com.skydss.flightcontrol.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.skydss.flightcontrol.common.client.HttpClients;
import com.skydss.flightcontrol.constant.DeviceUrlConst;
import com.skydss.flightcontrol.domain.vo.DockStateVO;
import com.skydss.flightcontrol.domain.vo.DroneLocationVO;
import com.skydss.flightcontrol.domain.vo.DroneStateVO;
import com.skydss.flightcontrol.domain.vo.VideoUrlVO;
import com.skydss.flightcontrol.service.IShowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class ShowServiceImpl implements IShowService {

    @Autowired
    private HttpClients httpClients;

    @Value("${flightControl.api.baseUrl:}")
    private String baseUrl;

    @Override
    public DockStateVO getDockInfo(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.SHOW_DOCK)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("getDockInfo result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            if (jsonObj.getInteger("code") == 200) {
                return jsonObj.getObject("data", DockStateVO.class);
            }
        }
        return DockStateVO.builder().build();
    }

    @Override
    public DroneStateVO getDroneInfo(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.SHOW_DRONE)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("getDroneInfo result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            if (jsonObj.getInteger("code") == 200) {
                return jsonObj.getObject("data", DroneStateVO.class);
            }
        }
        return DroneStateVO.builder().build();
    }

    @Override
    public DroneLocationVO getDroneLocation(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.SHOW_DRONE_LOCATION)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("getDroneLocation result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            if (jsonObj.getInteger("code") == 200) {
                return jsonObj.getObject("data", DroneLocationVO.class);
            }
        }
        return DroneLocationVO.builder().build();
    }

    @Override
    public String getDroneStatus(String sn) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.SHOW_DRONE_STATUS)
                .queryParam("sn", sn)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("getDroneStatus result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            if (jsonObj.getInteger("code") == 200) {
                return jsonObj.getString("data");
            }
        }
        return "";
    }

    @Override
    public List<String> getOnlineDevices() {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.SHOW_ONLINE_DEVICES)
                .toUriString();
        String result = httpClients.httpGet(url, null);
        log.info("getOnlineDevices result: {}", result);
        if (Objects.nonNull(result) && !result.isEmpty()) {
            JSONObject jsonObj = JSON.parseObject(result);
            if (jsonObj.getInteger("code") == 200) {
                return jsonObj.getList("data", String.class);
            }
        }
        return List.of();
    }

    @Override
    public List<VideoUrlVO> getVideoUrl(String sn){
        List<VideoUrlVO> urls = new ArrayList<>();

        String droneUrl = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.SHOW_DRONE_VIDEO_URL)
                .queryParam("sn", sn)
                .toUriString();
        String droneResult = httpClients.httpGet(droneUrl, null);
        log.info("droneUrl result: {}", droneResult);
        if (Objects.nonNull(droneResult) && !droneResult.isEmpty()) {
            JSONObject drone = JSON.parseObject(droneResult);
            if (drone.getInteger("code") == 200) {
                JSONArray data = drone.getJSONArray("data");
                if (data != null && !data.isEmpty()) {
                    for (int i = 0; i < data.size(); i++) {
                        VideoUrlVO vo = data.getObject(i, VideoUrlVO.class);
                        urls.add(vo);
                    }
                }
            }
        }

        String dockUrl = UriComponentsBuilder
                .fromHttpUrl(baseUrl + DeviceUrlConst.SHOW_DOCK_VIDEO_URL)
                .queryParam("sn", sn)
                .toUriString();
        String dockResult = httpClients.httpGet(dockUrl, null);
        log.info("dockUrl result: {}", droneResult);
        if (Objects.nonNull(dockResult) && !dockResult.isEmpty()) {
            JSONObject dock = JSON.parseObject(dockResult);
            if (dock.getInteger("code") == 200) {
                JSONArray data = dock.getJSONArray("data");
                if (data != null && !data.isEmpty()) {
                    for (int i = 0; i < data.size(); i++) {
                        VideoUrlVO vo = data.getObject(i, VideoUrlVO.class);
                        urls.add(vo);
                    }
                }
            }
        }
        return urls;
    }
}