package com.skydss.module.skydssdatacenter.aircraft.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.entity.AircraftModel;
import com.skydss.module.skydssdatacenter.aircraft.query.AircraftModelQuery;
import com.skydss.module.skydssdatacenter.aircraft.service.IAircraftModelService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 航空器机型 前端控制器
*
* @author yjh、ylp
* @date 2024-08-12
*/
@RestController
@RequestMapping("/aircraftModel")
public class AircraftModelController extends BaseController{

    @Autowired
    private IAircraftModelService aircraftModelService;

    /**
    * 查询航空器机型列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AircraftModelQuery aircraftModelQuery){
        return success(aircraftModelService.getAircraftModelsPage(aircraftModelQuery));
    }

    /**
    * 获取航空器机型详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(aircraftModelService.getInfoById(id));
    }

    /**
    * 新增航空器机型
    */
    @Log(title = "航空器机型管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AircraftModel aircraftModel){
        return toAjax(aircraftModelService.saveAircraftModel(aircraftModel));
    }

    /**
    * 修改航空器机型
    */
    @Log(title = "航空器机型管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AircraftModel aircraftModel){
        return toAjax(aircraftModelService.updateAircraftModel(aircraftModel));
    }

    /**
    * 删除航空器机型
    */
    @Log(title = "航空器机型管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(aircraftModelService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 导出航空器机型
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, AircraftModelQuery aircraftModelQuery)
    {
        List<AircraftModel> list= aircraftModelService.getAircraftModelsList(aircraftModelQuery);
        ExcelUtil<AircraftModel> util = new ExcelUtil<AircraftModel>(AircraftModel.class);
        util.exportExcel(response, list, "航空器机型表");
    }

    /**
     * 导出航空器机型ID
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<AircraftModel>  list= aircraftModelService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<AircraftModel> util = new ExcelUtil<AircraftModel>(AircraftModel.class);
        util.exportExcel(response, list, "航空器机型表");
    }


    /**
     * 导入航空器机型
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<AircraftModel> util = new ExcelUtil<AircraftModel>(AircraftModel.class);
        List<AircraftModel> aircraftList = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        int message = aircraftModelService.importAircraftModel(aircraftList, updateSupport, operName);
        return AjaxResult.success(message);
    }

    /**
     * 导出航空器机型表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<AircraftModel> util = new ExcelUtil<AircraftModel>(AircraftModel.class);
        util.importTemplateExcel(response, "航空器机型表");
    }


    /**
     * 导出航空器机型
     */
    @GetMapping("/exportSelect")
    public AjaxResult  exportSelect()
    {
        List<SelectDTO> list = aircraftModelService.getSelectDTO();
        return success(list);
    }
}
