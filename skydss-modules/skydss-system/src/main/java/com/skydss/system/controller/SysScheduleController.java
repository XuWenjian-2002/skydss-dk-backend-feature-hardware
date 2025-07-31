package com.skydss.system.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.system.domain.SysSchedule;
import com.skydss.system.query.SysScheduleQuery;
import com.skydss.system.service.ISysScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;

/**
* 日程表 前端控制器
*
* @author YLP
* 2024-10-24
*/
@RestController
@RequestMapping("/sysSchedule")
public class SysScheduleController extends BaseController{

    @Autowired
    private ISysScheduleService sysScheduleService;

    /**
    * 查询sys_schedule列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody SysScheduleQuery sysScheduleQuery){
        return success(sysScheduleService.getSysSchedulesPage(sysScheduleQuery));
    }

    /**
     * 查询sys_schedule列表title
     */
    @GetMapping("/filterContents")
    public AjaxResult  filterContents(){
        return success(sysScheduleService.getSysSchedulesList());
    }

    /**
     * 查询sys_schedule列表date
     */
    @PostMapping("/filterContentsByDate")
    public AjaxResult  filterContentsByDate(@RequestParam Date startDate){
        return success(sysScheduleService.getSysSchedulesListByDate(startDate));
    }


    /**
    * 获取sys_schedule详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(sysScheduleService.getInfoById(id));
    }

    /**
    * 新增sys_schedule
    */
    @Log(title = "sys_schedule管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysSchedule sysSchedule){
        return toAjax(sysScheduleService.saveSysSchedule(sysSchedule));
    }

    /**
    * 修改sys_schedule
    */
    @Log(title = "sys_schedule管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysSchedule sysSchedule){
        return toAjax(sysScheduleService.updateSysSchedule(sysSchedule));
    }

    /**
    * 删除sys_schedule
    */
    @Log(title = "sys_schedule管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(sysScheduleService.removeBatchByIds(Arrays.asList(ids)));
    }
}
