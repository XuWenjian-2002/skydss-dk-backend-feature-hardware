package com.skydss.manage.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.manage.query.AircraftQuery;
import com.skydss.manage.service.IAircraftModelService;
import com.skydss.manage.service.IAircraftService;
import com.skydss.manage.entity.Aircraft;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

/**
* 航空器 前端控制器
*
* @author yjh
* @date 2024-08-12
*/
@RestController
@RequestMapping("/aircraft")
public class AircraftController extends BaseController{

    @Autowired
    private IAircraftService aircraftService;

    @Autowired
    private IAircraftModelService aircraftModelService;

    /**
    * 查询航空器列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AircraftQuery aircraftQuery){
        return success(aircraftService.getAircraftsPage(aircraftQuery));
    }

    /**
    * 获取航空器详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(aircraftService.getInfoById(id));
    }

    /**
    * 新增航空器
    */
    @Log(title = "航空器管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody Aircraft aircraft){
        return toAjax(aircraftService.saveAircraft(aircraft));
    }

    /**
    * 修改航空器
    */
    @Log(title = "航空器管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Aircraft aircraft){
        return toAjax(aircraftService.updateAircraft(aircraft));
    }

    /**
    * 删除航空器
    */
    @Log(title = "航空器管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(aircraftService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 新增航空器
     */
    @Log(title = "航空器管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult remoteAdd(@Validated @RequestBody Aircraft aircraft){
        System.out.println("进入新增航空器" + System.currentTimeMillis());
        return toAjax(aircraftService.saveAircraft(aircraft));
    }

    /**
     * 修改航空器
     */
    @Log(title = "航空器管理", businessType = BusinessType.UPDATE)
    @PutMapping("edit")
    public AjaxResult remoteEdit(@RequestBody Aircraft aircraft){
        return toAjax(aircraftService.updateAircraft(aircraft));
    }

    /**
     * 根据SN码获取航空器信息
     */
    @GetMapping("/sn/{sn}")
    public AjaxResult getBySn(@PathVariable("sn") String sn){
        return success(aircraftService.getInfoBySn(sn));
    }

    /**
     * 根据sn码获取航空器机型id
     */
    @GetMapping("/deviceModelKey/{deviceModelKey}")
    public AjaxResult getIdByDeviceModelKey(@PathVariable("deviceModelKey") String deviceModelKey){
        return success(aircraftModelService.getIdByDeviceModelKey(deviceModelKey));
    }
}
