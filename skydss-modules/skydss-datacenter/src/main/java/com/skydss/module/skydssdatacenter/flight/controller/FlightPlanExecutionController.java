package com.skydss.module.skydssdatacenter.flight.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.device.entity.AirportEntity;
import com.skydss.module.skydssdatacenter.device.query.AirportQuery;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlanExecution;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlanExecution;
import com.skydss.module.skydssdatacenter.flight.query.FlightPlanExecutionQuery;
import com.skydss.module.skydssdatacenter.flight.query.FlightPlanExecutionQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightPlanExecutionService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 飞行计划执行表 前端控制器
*
* @author YLP
* @date 2024-09-03
*/
@RestController
@RequestMapping("/flightPlanExecution")
public class FlightPlanExecutionController extends BaseController{

    @Autowired
    private IFlightPlanExecutionService flightPlanExecutionService;

    /**
    * 查询flight_plan_execution列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightPlanExecutionQuery flightPlanExecutionQuery){
        return success(flightPlanExecutionService.getFlightPlanExecutionsPage(flightPlanExecutionQuery));
    }

    /**
    * 获取flight_plan_execution详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightPlanExecutionService.getInfoById(id));
    }

    /**
    * 新增flight_plan_execution
    */
    @Log(title = "flight_plan_execution管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightPlanExecution flightPlanExecution){
        return toAjax(flightPlanExecutionService.saveFlightPlanExecution(flightPlanExecution));
    }

    /**
    * 修改flight_plan_execution
    */
    @Log(title = "flight_plan_execution管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightPlanExecution flightPlanExecution){
        return toAjax(flightPlanExecutionService.updateFlightPlanExecution(flightPlanExecution));
    }

    /**
    * 删除flight_plan_execution
    */
    @Log(title = "flight_plan_execution管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightPlanExecutionService.removeBatchByIds(Arrays.asList(ids)));
    }
    /**
     * 导出飞行计划执行
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlightPlanExecutionQuery query)
    {
        List<FlightPlanExecution> list= flightPlanExecutionService.getFlightPlanExecutionsList(query);
        ExcelUtil<FlightPlanExecution> util = new ExcelUtil<FlightPlanExecution>(FlightPlanExecution.class);
        util.exportExcel(response, list, "飞行计划执行表");
    }

    /**
     * 导出飞行计划执行
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<FlightPlanExecution> list= flightPlanExecutionService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<FlightPlanExecution> util = new ExcelUtil<FlightPlanExecution>(FlightPlanExecution.class);
        util.exportExcel(response, list, "飞行计划执行表");
    }

    /**
     * 导入飞行计划执行
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlightPlanExecution> util = new ExcelUtil<FlightPlanExecution>(FlightPlanExecution.class);
        List<FlightPlanExecution> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = flightPlanExecutionService.importFlightPlanExecution(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlightPlanExecution> util = new ExcelUtil<FlightPlanExecution>(FlightPlanExecution.class);
        util.importTemplateExcel(response, "飞行计划执行表");
    }
}
