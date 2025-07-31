package com.skydss.module.skydssdatacenter.flight.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;

import com.skydss.module.skydssdatacenter.flight.entity.FlightDemand;
import com.skydss.module.skydssdatacenter.flight.query.FlightDemandQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightDemandService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 飞行需求表 前端控制器
*
* @author YLP
* @date 2024-09-03
*/
@RestController
@RequestMapping("/flightDemand")
public class FlightDemandController extends BaseController{

    @Autowired
    private IFlightDemandService flightDemandService;

    /**
    * 查询flight_demand列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightDemandQuery flightDemandQuery){
        return success(flightDemandService.getFlightDemandsPage(flightDemandQuery));
    }

    /**
    * 获取flight_demand详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightDemandService.getInfoById(id));
    }

    /**
    * 新增flight_demand
    */
    @Log(title = "flight_demand管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightDemand flightDemand){
        return toAjax(flightDemandService.saveFlightDemand(flightDemand));
    }

    /**
    * 修改flight_demand
    */
    @Log(title = "flight_demand管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightDemand flightDemand){
        return toAjax(flightDemandService.updateFlightDemand(flightDemand));
    }

    /**
    * 删除flight_demand
    */
    @Log(title = "flight_demand管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightDemandService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 导出飞行需求
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlightDemandQuery query)
    {
        List<FlightDemand> list= flightDemandService.getFlightDemandsList(query);
        ExcelUtil<FlightDemand> util = new ExcelUtil<FlightDemand>(FlightDemand.class);
        util.exportExcel(response, list, "飞行需求表");
    }


    /**
     * 导出飞行需求ID
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<FlightDemand> list= flightDemandService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<FlightDemand> util = new ExcelUtil<FlightDemand>(FlightDemand.class);
        util.exportExcel(response, list, "飞行需求表");
    }

    /**
     * 导入飞行需求
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlightDemand> util = new ExcelUtil<FlightDemand>(FlightDemand.class);
        List<FlightDemand> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = flightDemandService.importFlightDemand(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlightDemand> util = new ExcelUtil<FlightDemand>(FlightDemand.class);
        util.importTemplateExcel(response, "飞行需求表");
    }
}
