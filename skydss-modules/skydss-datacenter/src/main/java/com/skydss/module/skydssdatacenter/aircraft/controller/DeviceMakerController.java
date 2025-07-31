package com.skydss.module.skydssdatacenter.aircraft.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.aircraft.entity.AircraftModel;
import com.skydss.module.skydssdatacenter.aircraft.entity.DeviceMaker;
import com.skydss.module.skydssdatacenter.aircraft.mapper.DeviceMakerMapper;
import com.skydss.module.skydssdatacenter.aircraft.query.AircraftModelQuery;
import com.skydss.module.skydssdatacenter.aircraft.query.DeviceMakerQuery;
import com.skydss.module.skydssdatacenter.aircraft.service.IDeviceMakerService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 设备制造商 前端控制器
*
* @author yjh、ylp
* @date 2024-08-12
*/
@RestController
@RequestMapping("/deviceMaker")
public class DeviceMakerController extends BaseController{

    @Autowired
    private IDeviceMakerService deviceMakerService;

    /**
    * 查询设备制造商列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody DeviceMakerQuery deviceMakerQuery){
        return success(deviceMakerService.getDeviceMakersPage(deviceMakerQuery));
    }

    /**
    * 获取设备制造商详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(deviceMakerService.getInfoById(id));
    }

    /**
    * 新增设备制造商
    */
    @Log(title = "设备制造商管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DeviceMaker deviceMaker){
        return toAjax(deviceMakerService.saveDeviceMaker(deviceMaker));
    }

    /**
    * 修改设备制造商
    */
    @Log(title = "设备制造商管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DeviceMaker deviceMaker){
        return toAjax(deviceMakerService.updateDeviceMaker(deviceMaker));
    }

    /**
    * 删除设备制造商
    */
    @Log(title = "设备制造商管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(deviceMakerService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 导出设备制造商
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, DeviceMakerQuery query)
    {
        List<DeviceMaker> list= deviceMakerService.getDeviceMakersList(query);
        ExcelUtil<DeviceMaker> util = new ExcelUtil<DeviceMaker>(DeviceMaker.class);
        util.exportExcel(response, list, "设备制造商表");
    }

    /**
     * 导出航空器机型ID
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<DeviceMaker>  list= deviceMakerService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<DeviceMaker> util = new ExcelUtil<DeviceMaker>(DeviceMaker.class);
        util.exportExcel(response, list, "设备制造商表");
    }


    /**
     * 导入设备制造商
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DeviceMaker> util = new ExcelUtil<DeviceMaker>(DeviceMaker.class);
        List<DeviceMaker> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = deviceMakerService.importDeviceMaker(list, updateSupport, operName);
        return AjaxResult.success(message);
    }

    /**
     * 导出设备制造商模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DeviceMaker> util = new ExcelUtil<DeviceMaker>(DeviceMaker.class);
        util.importTemplateExcel(response, "设备制造商表");
    }
}
