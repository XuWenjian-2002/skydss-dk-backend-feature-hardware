package com.skydss.dataaccessplatform.flision.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccessplatform.common.util.TokenManager;
import com.skydss.dataaccessplatform.flision.dao.FlisionDockMapper;
import com.skydss.dataaccessplatform.flision.dao.FlisionFlightTaskMapper;
import com.skydss.dataaccessplatform.flision.dao.FlisionRcMapper;
import com.skydss.dataaccessplatform.flision.dto.FlisionFlightTaskResponse;
import com.skydss.dataaccessplatform.flision.dto.FlisionLiveQuery;
import com.skydss.dataaccessplatform.flision.dto.FlisionRcQuery;
import com.skydss.dataaccessplatform.flision.dto.FlisionRcResponse;
import com.skydss.dataaccessplatform.flision.entity.FlisionDock;
import com.skydss.dataaccessplatform.flision.entity.FlisionFlightTask;
import com.skydss.dataaccessplatform.flision.entity.FlisionRc;
import com.skydss.dataaccessplatform.flision.service.IFlisionDeviceService;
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

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Date;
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
public class FlisionDeviceServiceImpl extends ServiceImpl<FlisionFlightTaskMapper, FlisionFlightTask>  implements IFlisionDeviceService {

    @Autowired
    private FlisionRcMapper flisionRcMapper;
    @Autowired
    private FlisionFlightTaskMapper flisionFlightTaskMapper;
    @Value("${token.authUrl}")
    private String authUrl;
    @Value("${token.username}")
    private String username;
    @Value("${token.password}")
    private String password;

    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public JSONObject getDeviceDetails(String sn) {

        JSONObject deviceDetails = new JSONObject();
        String token = "";
        try {
            TokenManager tokenManager = new TokenManager(authUrl, authUrl, username, password);
            token = tokenManager.getToken();

            String url = authUrl + "/api/v2/workspace/flision/platform/cdji/device/" + sn;
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet authGet = new HttpGet(url);
            authGet.setHeader("Content-type", "application/json");
            authGet.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = httpClient.execute(authGet);
            String responseBody = EntityUtils.toString(response.getEntity());
            JSONObject result = objectMapper.readValue(responseBody, JSONObject.class);
            deviceDetails = result.getJSONObject("data");

            log.info("获取数据成功");

        } catch (Exception e) {
            log.error("获取token失败", e);
        }

        return deviceDetails;
    }

    @Override
    public List<JSONObject> getOnlineList(FlisionLiveQuery query) {

        List<JSONObject>  resultArray = new ArrayList();

        String token = "";
        try {
            TokenManager tokenManager = new TokenManager(authUrl, authUrl, username, password);
            token = tokenManager.getToken();

            String url = authUrl + "/api/v2/workspace/flision/api/live/getOnlineList?AppName=flision";
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet authGet = new HttpGet(url);
            authGet.setHeader("Content-type", "application/json");
            authGet.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = httpClient.execute(authGet);
            String responseBody = EntityUtils.toString(response.getEntity());
            JSONObject result = objectMapper.readValue(responseBody, JSONObject.class);
            JSONArray jsonArray = result.getJSONObject("data").getJSONObject("OnlineInfo").getJSONArray("LiveStreamOnlineInfo");

            //根据publishTime 进行筛选
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                Date publishTime = jsonObject.getDate("publishTime");
                //如果开始时间是null，则表示不限制开始时间

                if(query.getStartTime() == null && query.getEndTime() == null){
                    resultArray.add(jsonObject);
                } else if (query.getStartTime() == null && query.getEndTime() != null){
                    if (publishTime.before(query.getEndTime())){
                        resultArray.add(jsonObject);
                    }

                } else if (query.getStartTime() != null && query.getEndTime() == null)
                {
                   if( publishTime.after(query.getStartTime())){
                       resultArray.add(jsonObject);
                   }
                } else {
                    if (publishTime.after(query.getStartTime())&&publishTime.before(query.getEndTime())){
                        resultArray.add(jsonObject);
                    }
                }


            }
            log.info("获取数据成功");

        } catch (Exception e) {
            log.error("获取token失败", e);
        }

        return resultArray;
    }

    @Override
    public List<FlisionFlightTask> getFlightTaskList() {
       List<FlisionFlightTask> list = new ArrayList<>();
        String token = "";
        try {
            TokenManager tokenManager = new TokenManager(authUrl, authUrl, username, password);
            token = tokenManager.getToken();

            String url = authUrl + "/api/v2/workspace/flision/flightTask/findAndCountAll?waylineType=waypoint";
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet authGet = new HttpGet(url);
            authGet.setHeader("Content-type", "application/json");
            authGet.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = httpClient.execute(authGet);
            String responseBody = EntityUtils.toString(response.getEntity());
            FlisionFlightTaskResponse result = objectMapper.readValue(responseBody, FlisionFlightTaskResponse.class);
            list = result.getData().getContent();
            AsyncSaveOrUpdateFlightTasks(list);
            log.info("获取数据成功");

        } catch (Exception e) {
            log.error("获取token失败", e);
        }

        return list;
    }

    @Override
    public List<JSONObject> getMediaFileList(String flightId) {
        List<JSONObject> deviceDetails = new ArrayList<JSONObject>();
        String token = "";
        try {
            TokenManager tokenManager = new TokenManager(authUrl, authUrl, username, password);
            token = tokenManager.getToken();

            String url = authUrl + "/api/v2/workspace/flision/api/atc/media/file/search?flightId=" + flightId;
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet authGet = new HttpGet(url);
            authGet.setHeader("Content-type", "application/json");
            authGet.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = httpClient.execute(authGet);
            String responseBody = EntityUtils.toString(response.getEntity());
            JSONObject result = objectMapper.readValue(responseBody, JSONObject.class);
            deviceDetails = result.getJSONObject("data").getList("content", JSONObject.class);
            //添加文件预览和下载地址
            if (deviceDetails.size() > 0) {
                for (JSONObject jsonObject : deviceDetails){
                    String downloadUrl = authUrl + "/api/oss/download?path=" + jsonObject.getString("objectKey");
                    authGet = new HttpGet(downloadUrl);
                    authGet.setHeader("Content-type", "application/json");
                    authGet.setHeader("Authorization", "Bearer " + token);
                    response = httpClient.execute(authGet);
                    String responseBodyDownload = EntityUtils.toString(response.getEntity());
                    JSONObject resultDownload = objectMapper.readValue(responseBodyDownload, JSONObject.class);
                    String data = resultDownload.getString("data");
                    //fileDownloadUrl data 截取？前的字符
                    String filePreviewUrl = data.substring(0, data.indexOf("?"));;
                    jsonObject.put("fileDownloadUrl", data);
                    jsonObject.put("filePreviewUrl", filePreviewUrl);
                }
            }

            log.info("获取数据成功");

        } catch (Exception e) {
            log.error("获取token失败", e);
        }

        return deviceDetails;
    }

    @Override
    public String getMediaFileUrl(String path) {
        return "";
    }

    @Override
    public List<List<String>> getWaylineList(String waylineName) {
        List<List<String>> wayLineList = new ArrayList<>();
        try {
            String token = "";
            TokenManager tokenManager = new TokenManager(authUrl, authUrl, username, password);
            token = tokenManager.getToken();
            String url = authUrl + "/api/v2/workspace/flision/flightWayline/findAndCountAll?type=waypoint&name=" +
                     URLEncoder.encode(waylineName, "UTF-8");;
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet authGet = new HttpGet(url);
            authGet.setHeader("Content-type", "application/json");
            authGet.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = httpClient.execute(authGet);
            String responseBody = EntityUtils.toString(response.getEntity());
            JsonNode result = objectMapper.readTree(responseBody);
            JsonNode data = result.path("data");
            JsonNode firstDataElement = data.path(0);
            JsonNode prop = firstDataElement.path("prop");
            JsonNode wayLineTrackNode = prop.path("waylineTrack");
            wayLineList = objectMapper.convertValue(wayLineTrackNode, List.class);
            //获取prop下的waylineTrack[[1.231,2,3],[1,2,3]]


        } catch (Exception e) {
            log.error("获取数据失败", e);
        }
        return wayLineList;
    }

    @Async
    public void AsyncSaveOrUpdateFlightTasks(List<FlisionFlightTask> list)  {

       int i =  flisionFlightTaskMapper.deleteAll();
       if (i > 0){
           list.forEach(FlisionFlightTask -> flisionFlightTaskMapper.insert(FlisionFlightTask));
       } else {
           flisionFlightTaskMapper.deleteAll();
           list.forEach(FlisionFlightTask -> flisionFlightTaskMapper.insert(FlisionFlightTask));

       }
        //批量插入数据

    }

}