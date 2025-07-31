package com.skydss.dataaccess.dji.remotedebug.controller;

import com.dji.sdk.common.HttpResultResponse;
import com.skydss.dataaccess.dji.remotedebug.model.enums.RemoteDebugMethodEnum;
import com.skydss.dataaccess.dji.remotedebug.model.param.RemoteDebugParam;
import com.skydss.dataaccess.dji.remotedebug.service.IRemoteDebugService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 远程调试
 * @version 1.2
 */
@RestController
@Slf4j
@RequestMapping("dji/remote-debug/devices")
public class RemoteDebugController {

    @Autowired
    private IRemoteDebugService remoteDebugService;

    /**
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     * 机场重启进度、飞行器开机进度、飞行器关机进度、飞行器数据格式化进度、机场数据格式化进度、打开舱盖进度、关闭舱盖进度、
     * 推杆展开进度、推杆闭合进度、打开充电进度、关闭充电进度、eSIM 激活进度、eSIM 的运营商切换进
     * @param sn
     * @param serviceIdentifier
     * @param param
     * @return
     */
    @PostMapping("/{sn}/dock/{service_identifier}")
    public HttpResultResponse remoteDebugDock(@PathVariable String sn,
                                              @PathVariable("service_identifier") String serviceIdentifier,
                                              @Valid @RequestBody(required = false) RemoteDebugParam param) {
        return remoteDebugService.remoteDebugDock(sn, RemoteDebugMethodEnum.find(serviceIdentifier), param);
    }


}
