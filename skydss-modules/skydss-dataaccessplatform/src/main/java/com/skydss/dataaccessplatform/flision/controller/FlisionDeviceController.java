package com.skydss.dataaccessplatform.flision.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.core.web.page.TableDataInfo;
import com.skydss.dataaccessplatform.flision.dto.*;
import com.skydss.dataaccessplatform.flision.entity.FlisionDock;
import com.skydss.dataaccessplatform.flision.entity.FlisionDrone;
import com.skydss.dataaccessplatform.flision.entity.FlisionRc;
import com.skydss.dataaccessplatform.flision.service.IFlisionDeviceService;
import com.skydss.dataaccessplatform.flision.service.IFlisionDockService;
import com.skydss.dataaccessplatform.flision.service.IFlisionDroneService;
import com.skydss.dataaccessplatform.flision.service.IFlisionRcService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.alibaba.fastjson2.JSONObject;
import java.util.List;

/**
* 1 前端控制器
*
* @author yjh
* @date 2024-11-20
*/
@RestController
@Slf4j
@RequestMapping("")
public class FlisionDeviceController extends BaseController{

    @Autowired
    private IFlisionDockService flisionDockService;

    @Autowired
    private IFlisionDroneService flisionDroneService;

     @Autowired
    private IFlisionRcService flisionRcService;

     @Autowired
     private IFlisionDeviceService flisionDevice;
    /**
    * 查询flision_dock列表
    */
    @PostMapping("/flisionDock/list")
    public AjaxResult list(@RequestBody FlisionDockQuery flisionDockQuery){
        return null;
//        return success(flisionDockService.getFlisionDocksPage(flisionDockQuery));
    }
     /**
    * 查询flision_Drone列表
    */
    @PostMapping("/flisionDrone/list")
    public AjaxResult list(@RequestBody FlisionDroneQuery flisionDroneQuery){
        return null;
//        return success(flisionDroneService.getFlisionDronesPage(flisionDroneQuery));
    }

    /**
    * 查询flision_Rc列表
    */
    @PostMapping("/flisionRc/list")
    public AjaxResult list(@RequestBody FlisionRcQuery flisionRcQuery){
        return null;
//        return success(flisionRcService.getFlisionRcsPage(flisionRcQuery));
    }
    /**
    * 获取设备列表
    */
    @PostMapping("/flision/deviceList")
    public AjaxResult deviceList(){
        return null;
//        FlisionDeviceDTO flisionDeviceDTO = new FlisionDeviceDTO();
//        flisionDeviceDTO.setDroneList(flisionDroneService.getFlisionDronesPage(new FlisionDroneQuery()));
//        flisionDeviceDTO.setRcList(flisionRcService.getFlisionRcsPage(new FlisionRcQuery()));
//        flisionDeviceDTO.setDockList(flisionDockService.getFlisionDocksPage(new FlisionDockQuery()));
//        return success(flisionDeviceDTO);
    }
    /**
     * 查询设备详情
     */
     @PostMapping("/flision/deviceDetails")
    public AjaxResult deviceDetails(@RequestParam("sn") String sn){
         return null;
//         return success(flisionDevice.getDeviceDetails(sn));
    }

    /**
     * 获取在线直播列表
     */
    @PostMapping("/flision/onlineLiveList")
    public AjaxResult liveList(@RequestBody FlisionLiveQuery query){
        return null;
//        return success(flisionDevice.getOnlineList(query));
    }

    /**
     * 获取架次列表
     */
    @PostMapping("/flision/getFlightTaskList")
    public AjaxResult getFlightTaskList(){
        return null;
//        return success(flisionDevice.getFlightTaskList());
    }

    /**
     * 查询媒体文件列表
     */
    @PostMapping("/flision/getMediaFile")
    public AjaxResult getMediaFile(@RequestParam("flightId") String flightId){
        return null;
//        return success(flisionDevice.getMediaFileList(flightId));
    }

    /**
     * 获取媒体文件地址
     */
    @PostMapping("/flision/getMediaFileUrl")
    public AjaxResult getMediaFileUrl(@RequestParam("path") String path){
        return null;
//        return success(flisionDevice.getMediaFileUrl(path));
    }

    /**
     * 获取航线航点信息
     *
     */
    @PostMapping("/flision/getWaylineList")
    public AjaxResult getWaylineList(@RequestParam("waylineName") String waylineName){
        return null;
//        return success(flisionDevice.getWaylineList(waylineName));
    }
}
