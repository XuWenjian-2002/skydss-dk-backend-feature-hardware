package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.manage.entity.AirspaceRoute;
import com.skydss.manage.service.IAirspaceRouteService;
import com.skydss.manage.query.AirspaceRouteQuery;
import com.skydss.common.core.web.controller.BaseController;

import java.util.Arrays;

/**
* 航道 前端控制器
*
* @author yjh
* @date 2024-11-26
*/
@RestController
@RequestMapping("/airspaceRoute")
public class AirspaceRouteController extends BaseController{

    private static final Logger log = LoggerFactory.getLogger(AirspaceRouteController.class);

    @Autowired
    private IAirspaceRouteService airspaceRouteService;

    /**
    * 查询airspace_route列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AirspaceRouteQuery airspaceRouteQuery){
        return success(airspaceRouteService.getAirspaceRoutesPage(airspaceRouteQuery));
    }

    /**
    * 获取airspace_route详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(airspaceRouteService.getInfoById(id));
    }

    /**
    * 新增airspace_route
    */
    @Log(title = "airspace_route管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody AirspaceRoute airspaceRoute){
        log.info("==========进入新增航道==========");
        return toAjax(airspaceRouteService.saveAirspaceRoute(airspaceRoute));
    }

    /**
     * 新增airspace_route并获取ID
     */
    @Log(title = "airspace_route管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public String getAdd(@Validated @RequestBody AirspaceRoute airspaceRoute){
        System.out.println(airspaceRoute);
        return airspaceRouteService.getSaveAirspaceRoute(airspaceRoute);
    }
    /**
    * 修改airspace_route
    */
    @Log(title = "airspace_route管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AirspaceRoute airspaceRoute){
        return toAjax(airspaceRouteService.updateAirspaceRoute(airspaceRoute));
    }

    /**
    * 删除airspace_route
    */
    @Log(title = "airspace_route管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(airspaceRouteService.removeBatchByIds(Arrays.asList(ids)));
    }


}
