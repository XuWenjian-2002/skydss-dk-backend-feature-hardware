package com.skydss.dataaccessplatform.flision.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.dataaccessplatform.flision.dto.FlisionLiveQuery;
import com.skydss.dataaccessplatform.flision.entity.FlisionDock;
import com.skydss.dataaccessplatform.flision.entity.FlisionFlightTask;

import java.util.List;

/**
 * 1
 *
 * @author yjh 
 * @since 2024-11-20
 */
public interface IFlisionDeviceService extends IService<FlisionFlightTask>  {


       JSONObject getDeviceDetails(String sn);

       List<JSONObject> getOnlineList(FlisionLiveQuery query);

       List<FlisionFlightTask> getFlightTaskList();

       List<JSONObject> getMediaFileList(String flightId);

       String getMediaFileUrl(String path);

       List<List<String>> getWaylineList(String waylineName);
}