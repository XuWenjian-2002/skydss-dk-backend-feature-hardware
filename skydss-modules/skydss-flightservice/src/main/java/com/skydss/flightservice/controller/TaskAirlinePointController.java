package com.skydss.flightservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import com.skydss.flightservice.service.ITaskAirlinePointService;
import com.skydss.common.core.web.controller.BaseController;

/**
* 任务航点表，记录任务的航点信息 前端控制器
*
* @author yjh
* @date 2025-07-04
*/
@RestController
public class TaskAirlinePointController extends BaseController{

    @Autowired
    private ITaskAirlinePointService taskAirlinePointService;

}
