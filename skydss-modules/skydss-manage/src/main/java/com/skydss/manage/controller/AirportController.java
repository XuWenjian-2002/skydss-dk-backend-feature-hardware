package com.skydss.manage.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.manage.entity.Airport;
import com.skydss.manage.query.AirportQuery;
import com.skydss.manage.service.IAirportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
/**
* 起降场 前端控制器
*
* @author yjh
* @date 2024-08-21
*/
@RestController
@RequestMapping("/airport")
public class AirportController extends BaseController{

    @Autowired
    private IAirportService airportService;

    /**
    * 查询起降场列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AirportQuery airportQuery){
        return success(airportService.getAirportsPage(airportQuery));
    }

    /**
    * 获取起降场详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(airportService.getInfoById(id));
    }

    /**
    * 新增起降场
    */
    @Log(title = "起降场管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Valid @Validated @RequestBody Airport airport){
        return toAjax(airportService.saveAirport(airport));
    }

    /**
    * 修改起降场
    */
    @Log(title = "起降场管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Valid @RequestBody Airport airport){
        return toAjax(airportService.updateAirport(airport));
    }

    /**
    * 删除起降场
    */
    @Log(title = "起降场管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(airportService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 根据SN码获取航空器信息
     */
    @GetMapping("/sn/{sn}")
    public AjaxResult getBySn(@PathVariable("sn") String sn){
        return success(airportService.getInfoBySn(sn));
    }
}
