package com.skydss.module.skydssdatacenter.flight.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.flight.entity.FlightMission;
import com.skydss.module.skydssdatacenter.flight.query.FlightMissionQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightMissionService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 飞行任务 前端控制器
*
* @author YLP
* @date 2024-09-03
*/
@RestController
@RequestMapping("/flightMission")
public class FlightMissionController extends BaseController{

    @Autowired
    private IFlightMissionService flightMissionService;

    /**
    * 查询flight_mission列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightMissionQuery flightMissionQuery){
        return success(flightMissionService.getFlightMissionsPage(flightMissionQuery));
    }

    /**
    * 获取flight_mission详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightMissionService.getInfoById(id));
    }

    /**
    * 新增flight_mission
    */
    @Log(title = "flight_mission管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightMission flightMission){
        return toAjax(flightMissionService.saveFlightMission(flightMission));
    }

    /**
    * 修改flight_mission
    */
    @Log(title = "flight_mission管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightMission flightMission){
        return toAjax(flightMissionService.updateFlightMission(flightMission));
    }

    /**
    * 删除flight_mission
    */
    @Log(title = "flight_mission管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightMissionService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 导出飞行任务
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlightMissionQuery query)
    {
        List<FlightMission> list= flightMissionService.getFlightMissionsList(query);
        ExcelUtil<FlightMission> util = new ExcelUtil<FlightMission>(FlightMission.class);
        util.exportExcel(response, list, "飞行任务表");
    }

    /**
     * 导出飞行任务
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<FlightMission> list= flightMissionService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<FlightMission> util = new ExcelUtil<FlightMission>(FlightMission.class);
        util.exportExcel(response, list, "飞行任务表");
    }

    /**
     * 导入飞行任务
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlightMission> util = new ExcelUtil<FlightMission>(FlightMission.class);
        List<FlightMission> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = flightMissionService.importFlightMission(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlightMission> util = new ExcelUtil<FlightMission>(FlightMission.class);
        util.importTemplateExcel(response, "飞行任务表");
    }
}
