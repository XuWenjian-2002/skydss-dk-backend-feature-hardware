package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.manage.entity.FlightDemand;
import com.skydss.manage.query.FlightDemandQuery;
import com.skydss.manage.service.IFlightDemandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.skydss.common.core.web.controller.BaseController;

import java.util.Arrays;

/**
 * 飞行需求 前端控制器
 *
 * @author yjh
 * @since 2024-08-07
 */
@RestController
@RequestMapping("/flight/demand")
public class FlightDemandController extends BaseController {

    @Autowired
    private IFlightDemandService flightDemandService;

    /**
     * 获取飞行需求列表
     */
    //@RequiresPermissions("system:menu:list")
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightDemandQuery flightDemandQuery) {

        if (flightDemandQuery == null) {
            return error("Invalid request parameters");
        }
        try {
            return success(flightDemandService.getFlightDemandsPage(flightDemandQuery));
        } catch (Exception e) {
            //log.error("Error occurred while fetching flight demands", e);
            return error("Failed to fetch flight demands");
        }

    }

    /**
     * 根据id获取详细信息
     */
    //@RequiresPermissions("system:menu:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable String id) {
        return success(flightDemandService.getInfoById(id));
    }

    /**
     * 新增需求
     */
    //@RequiresPermissions("system:user:add")
    @Log(title = "飞行需求管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody FlightDemand flightDemand) {

        return toAjax(flightDemandService.saveFlightDemand(flightDemand));
    }

    /**
     * 修改需求
     */
    //@RequiresPermissions("system:user:edit")
    @Log(title = "飞行需求管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody FlightDemand flightDemand) {
        return toAjax(flightDemandService.updateFlightDemand(flightDemand));
    }

    /**
     * 删除需求
     */
    //@RequiresPermissions("system:menu:remove")
    @Log(title = "飞行需求管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids) {
        boolean b = flightDemandService.removeBatchByIds(Arrays.asList(ids));
        return toAjax(b);
    }


}
