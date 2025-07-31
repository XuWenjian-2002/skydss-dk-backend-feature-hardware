package com.skydss.dataaccess.dji.control.controller;

import com.dji.sdk.common.HttpResultResponse;
import com.skydss.dataaccess.dji.control.model.enums.DroneAuthorityEnum;
import com.skydss.dataaccess.dji.control.model.param.*;
import com.skydss.dataaccess.dji.control.service.IControlService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * @author sean
 * @version 1.2
 * @date 2022/7/29
 */
@RestController
@Slf4j
@RequestMapping("dji/control/devices")
public class DockController {

    @Autowired
    private IControlService controlService;

    /**
     * 控制飞机一键起飞
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     * @param sn 设备序列号
     * @param param 起飞到指定点所需的参数，包括目标位置、速度等
     * @return 返回一个 HttpResultResponse 对象，表示操作的结果。
     */
    @PostMapping("/{sn}/jobs/takeoff-to-point")
    public HttpResultResponse takeoffToPoint(@PathVariable String sn, @Valid @RequestBody TakeoffToPointParam param) {
        return controlService.takeoffToPoint(sn, param);
    }

    /**
     * 控制飞机flyto 飞向目标点
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     * @param sn 设备序列号
     * @param param 飞向目标点所需的参数，包括目标位置、速度等
     * @return 返回一个 HttpResultResponse 对象，表示操作的结果。
     */
    @PostMapping("/{sn}/jobs/fly-to-point")
    public HttpResultResponse flyToPoint(@PathVariable String sn, @Valid @RequestBody FlyToPointParam param) {
        return controlService.flyToPoint(sn, param);
    }

    /**
     * 更新 flyto 目标点
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     * @param sn 设备序列号
     * @param param 更新 flyto 目标点所需的参数，包括目标位置、速度等
     * @return 返回一个 HttpResultResponse 对象，表示操作的结果。
     */
    @PostMapping("/{sn}/jobs/fly-to-point-update")
    public HttpResultResponse flyToPointUpdate(@PathVariable String sn, @Valid @RequestBody FlyToPointParamUpdate param) {
        return controlService.flyToPointUpdate(sn, param);
    }

    /**
     * 结束 flyto 飞向目标点任务
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param sn 设备的序列号，通过路径变量传递，用于标识具体的设备。
     * @return 返回一个 HttpResultResponse 对象，表示操作的结果。
     */
    @DeleteMapping("/{sn}/jobs/fly-to-point-stop")
    public HttpResultResponse flyToPointStop(@PathVariable String sn) {
        return controlService.flyToPointStop(sn);
    }

    /**
     * 飞行控制权抢夺。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param sn 设备的序列号，通过路径变量传递，用于标识具体的设备。
     * @return 返回一个 HttpResultResponse 对象，表示操作的结果。
     */
    @PostMapping("/{sn}/authority/flight")
    public HttpResultResponse seizeFlightAuthority(@PathVariable String sn) {
        return controlService.seizeAuthority(sn, DroneAuthorityEnum.FLIGHT, null);
    }

    /**
     * 负载控制权抢夺
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param sn 序列号
     * @param param 负载控制参数，包含了请求获取控制权所需的信息
     * @return 返回一个HttpResultResponse对象，包含获取控制权操作的结果信息
     */
    @PostMapping("/{sn}/authority/payload")
    public HttpResultResponse seizePayloadAuthority(@PathVariable String sn, @Valid @RequestBody DronePayloadParam param) {
        return controlService.seizeAuthority(sn, DroneAuthorityEnum.PAYLOAD, param);
    }

    @PostMapping("/{sn}/payload/commands")
    public HttpResultResponse payloadCommands(@PathVariable String sn, @Valid @RequestBody PayloadCommandsParam param) throws Exception {
        param.setSn(sn);
        return controlService.payloadCommands(param);
    }


}
