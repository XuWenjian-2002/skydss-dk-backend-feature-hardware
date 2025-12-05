package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.entity.AircraftModel;
import com.skydss.manage.query.AircraftModelQuery;
import com.skydss.manage.service.IAircraftModelService;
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
import com.skydss.common.core.web.controller.BaseController;

import java.util.Arrays;

/**
* 航空器机型 前端控制器
*
* @author yjh
* @date 2024-08-12
*/
@RestController
@RequestMapping("/aircraftModel")
public class AircraftModelController extends BaseController{

    @Autowired
    private IAircraftModelService aircraftModelService;

    /**
    * 查询航空器机型列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AircraftModelQuery aircraftModelQuery){
        return success(aircraftModelService.getAircraftModelsPage(aircraftModelQuery));
    }

    /**
    * 获取航空器机型详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(aircraftModelService.getInfoById(id));
    }

    /**
    * 新增航空器机型
    */
    @Log(title = "航空器机型管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody AircraftModel aircraftModel){
        return toAjax(aircraftModelService.saveAircraftModel(aircraftModel));
    }

    /**
    * 修改航空器机型
    */
    @Log(title = "航空器机型管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AircraftModel aircraftModel){
        return toAjax(aircraftModelService.updateAircraftModel(aircraftModel));
    }

    /**
    * 删除航空器机型
    */
    @Log(title = "航空器机型管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(aircraftModelService.removeBatchByIds(Arrays.asList(ids)));
    }
}
