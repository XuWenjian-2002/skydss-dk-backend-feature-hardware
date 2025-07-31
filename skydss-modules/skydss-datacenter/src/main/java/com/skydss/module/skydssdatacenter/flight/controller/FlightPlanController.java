package com.skydss.module.skydssdatacenter.flight.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlan;
import com.skydss.module.skydssdatacenter.flight.query.FlightPlanQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightPlanService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 飞行计划表 前端控制器
*
* @author YLP
* @date 2024-09-03
*/
@RestController
@RequestMapping("/flightPlan")
public class FlightPlanController extends BaseController{

    @Autowired
    private IFlightPlanService flightPlanService;

    /**
    * 查询flight_plan列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightPlanQuery flightPlanQuery){
        return success(flightPlanService.getFlightPlansPage(flightPlanQuery));
    }

    /**
    * 获取flight_plan详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightPlanService.getInfoById(id));
    }

    /**
    * 新增flight_plan
    */
    @Log(title = "flight_plan管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightPlan flightPlan){
        return toAjax(flightPlanService.saveFlightPlan(flightPlan));
    }

    /**
    * 修改flight_plan
    */
    @Log(title = "flight_plan管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightPlan flightPlan){
        return toAjax(flightPlanService.updateFlightPlan(flightPlan));
    }

    /**
    * 删除flight_plan
    */
    @Log(title = "flight_plan管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightPlanService.removeBatchByIds(Arrays.asList(ids)));
    }
    /**
     * 导出飞行计划
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlightPlanQuery query)
    {
        List<FlightPlan> list= flightPlanService.getFlightPlansList(query);
        ExcelUtil<FlightPlan> util = new ExcelUtil<FlightPlan>(FlightPlan.class);
        util.exportExcel(response, list, "飞行计划表");
    }

    /**
     * 导出飞行计划
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<FlightPlan> list= flightPlanService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<FlightPlan> util = new ExcelUtil<FlightPlan>(FlightPlan.class);
        util.exportExcel(response, list, "飞行计划表");
    }

    /**
     * 导入飞行计划
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlightPlan> util = new ExcelUtil<FlightPlan>(FlightPlan.class);
        List<FlightPlan> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = flightPlanService.importFlightPlan(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlightPlan> util = new ExcelUtil<FlightPlan>(FlightPlan.class);
        util.importTemplateExcel(response, "飞行计划表");
    }
}
