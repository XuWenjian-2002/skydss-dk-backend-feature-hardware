package com.skydss.module.skydssdatacenter.flight.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;

import com.skydss.module.skydssdatacenter.flight.entity.FlightData;
import com.skydss.module.skydssdatacenter.flight.query.FlightDataQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightDataService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 飞行数据表 前端控制器
*
* @author YLP
* @date 2024-09-03
*/
@RestController
@RequestMapping("/flightData")
public class FlightDataController extends BaseController{

    @Autowired
    private IFlightDataService flightDataService;

    /**
    * 查询flight_data列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightDataQuery flightDataQuery){
        return success(flightDataService.getFlightDatasPage(flightDataQuery));
    }

    /**
    * 获取flight_data详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightDataService.getInfoById(id));
    }

    /**
    * 新增flight_data
    */
    @Log(title = "flight_data管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightData flightData){
        return toAjax(flightDataService.saveFlightData(flightData));
    }

    /**
    * 修改flight_data
    */
    @Log(title = "flight_data管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightData flightData){
        return toAjax(flightDataService.updateFlightData(flightData));
    }

    /**
    * 删除flight_data
    */
    @Log(title = "flight_data管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightDataService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 导出飞行数据
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlightDataQuery query)
    {
        List<FlightData> list= flightDataService.getFlightDatasList(query);
        ExcelUtil<FlightData> util = new ExcelUtil<FlightData>(FlightData.class);
        util.exportExcel(response, list, "飞行数据表");
    }


    /**
     * 导出飞行数据ID
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response,@RequestBody List<String> ids)
    {
        List<FlightData> list= flightDataService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<FlightData> util = new ExcelUtil<FlightData>(FlightData.class);
        util.exportExcel(response, list, "飞行数据表");
    }

    /**
     * 导入飞行数据
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlightData> util = new ExcelUtil<FlightData>(FlightData.class);
        List<FlightData> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = flightDataService.importFlightData(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlightData> util = new ExcelUtil<FlightData>(FlightData.class);
        util.importTemplateExcel(response, "飞行数据表");
    }
}
