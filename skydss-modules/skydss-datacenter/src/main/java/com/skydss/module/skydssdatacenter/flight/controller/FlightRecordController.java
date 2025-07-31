package com.skydss.module.skydssdatacenter.flight.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.flight.entity.FlightRecord;
import com.skydss.module.skydssdatacenter.flight.query.FlightRecordQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightRecordService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 飞行记录 前端控制器
*
* @author YLP
* @date 2024-09-03
*/
@RestController
@RequestMapping("/flightRecord")
public class FlightRecordController extends BaseController{

    @Autowired
    private IFlightRecordService flightRecordService;

    /**
    * 查询flight_record列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightRecordQuery flightRecordQuery){
        return success(flightRecordService.getFlightRecordsPage(flightRecordQuery));
    }

    /**
    * 获取flight_record详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightRecordService.getInfoById(id));
    }

    /**
    * 新增flight_record
    */
    @Log(title = "flight_record管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightRecord flightRecord){
        return toAjax(flightRecordService.saveFlightRecord(flightRecord));
    }

    /**
    * 修改flight_record
    */
    @Log(title = "flight_record管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightRecord flightRecord){
        return toAjax(flightRecordService.updateFlightRecord(flightRecord));
    }

    /**
    * 删除flight_record
    */
    @Log(title = "flight_record管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightRecordService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 导出飞行记录
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlightRecordQuery query)
    {
        List<FlightRecord> list= flightRecordService.getFlightRecordsList(query);
        ExcelUtil<FlightRecord> util = new ExcelUtil<FlightRecord>(FlightRecord.class);
        util.exportExcel(response, list, "飞行记录表");
    }

    /**
     * 导出飞行记录
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<FlightRecord> list= flightRecordService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<FlightRecord> util = new ExcelUtil<FlightRecord>(FlightRecord.class);
        util.exportExcel(response, list, "飞行记录表");
    }

    /**
     * 导入飞行记录
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlightRecord> util = new ExcelUtil<FlightRecord>(FlightRecord.class);
        List<FlightRecord> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = flightRecordService.importFlightRecord(list, updateSupport, operName);
        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlightRecord> util = new ExcelUtil<FlightRecord>(FlightRecord.class);
        util.importTemplateExcel(response, "飞行记录表");
    }
}
