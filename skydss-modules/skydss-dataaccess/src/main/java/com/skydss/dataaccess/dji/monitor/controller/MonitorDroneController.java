package com.skydss.dataaccess.monitor.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.dataaccess.dji.monitor.service.IMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 实时数据
 *
 * @author yjh
 * @since 2024-09-18
 */
@RestController
@RequestMapping("/monitor/drone")
public class MonitorDroneController extends BaseController {

    @Autowired
    private IMonitorService monitorService;

    /**
     * 获取正在飞行的无人机列表
     */
    @GetMapping("/flying")
    public AjaxResult getFlyingList(){
        monitorService.getFlyingList();
        return success();
    }

}
