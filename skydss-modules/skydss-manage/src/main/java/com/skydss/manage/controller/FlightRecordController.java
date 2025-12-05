package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.entity.FlightRecord;
import com.skydss.manage.query.FlightRecordQuery;
import com.skydss.manage.service.IFlightRecordService;
import org.springframework.beans.factory.annotation.Autowired;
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
import com.skydss.common.core.web.controller.BaseController;

import java.util.Arrays;

/**
* 飞行记录 前端控制器
*
* @author yjh
* @date 2024-09-02
*/
@RestController
@RequestMapping("/flightRecord")
public class FlightRecordController extends BaseController{

    @Autowired
    private IFlightRecordService flightRecordService;

    /**
    * 查询飞行记录列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightRecordQuery flightRecordQuery){
        return success(flightRecordService.getFlightRecordsPage(flightRecordQuery));
    }

    /**
    * 获取飞行记录详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightRecordService.getInfoById(id));
    }

    /**
    * 新增飞行记录
    */
    @Log(title = "飞行记录管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightRecord flightRecord){
        return toAjax(flightRecordService.saveFlightRecord(flightRecord));
    }

    /**
    * 修改飞行记录
    */
    @Log(title = "飞行记录管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightRecord flightRecord){
        return toAjax(flightRecordService.updateFlightRecord(flightRecord));
    }

    /**
    * 删除飞行记录
    */
    @Log(title = "飞行记录管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightRecordService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 根据飞行计划id获取飞行记录详细信息
     */
    @GetMapping("/byPlanId/{flightPlanId}")
    public AjaxResult getInfoByPlanId(@PathVariable("flightPlanId") String flightPlanId){
        return success(flightRecordService.getInfoByPlanId(flightPlanId));
    }
}
