package com.skydss.module.skydssdatacenter.aircraft.controller;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.aircraft.dto.AircraftDTO;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.entity.AircraftModel;
import com.skydss.module.skydssdatacenter.aircraft.query.AircraftQuery;
import com.skydss.module.skydssdatacenter.aircraft.service.IAircraftModelService;
import com.skydss.module.skydssdatacenter.aircraft.service.IAircraftService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
* 航空器 前端控制器
*
* @author yjh、ylp
* @date 2024-08-12
*/
@RestController
@RequestMapping("/aircraft")
public class AircraftController extends BaseController{

    @Autowired
    private IAircraftService aircraftService;


    /**
     * 获取航空器列表信息
     */
    @PostMapping("/list/activiti")
    public AjaxResult getInfoPage(@RequestBody AircraftQuery query){
        return success(aircraftService.getAircraftsPageByNewQuery(query));
    }


    /**
     * 根据一串ID筛选航空器,返回AjaxResult
     */

    @GetMapping("/getByIds/{ids}")
    public AjaxResult getByIds(@PathVariable("ids") String[] ids){
        List<Aircraft> aircrafts = aircraftService.getInfoByIdS(ids);
        return success(aircrafts);
    }

    /**
     * 根据一串ID筛选航空器,返回AjaxResult,分页
     */

    @PostMapping("/getByIdsPage/{ids}")
    public AjaxResult getByIdsPage(@PathVariable("ids") String[] ids,@RequestBody AircraftQuery query){
        IPage<Aircraft> aircrafts = aircraftService.getInfoByIdSPage(ids,query);
        return success(aircrafts);
    }

    /**
     * 根据一串ID筛选航空器,返回AjaxResult
     */

    @GetMapping("/getListByIds/{ids}")
    public List<Aircraft> getListByIds(@PathVariable("ids") String[] ids){

        List<Aircraft> aircrafts = aircraftService.getInfoByIdS(ids);
        System.out.println(aircrafts);
        return aircrafts;
    }

    /**
    * 查询航空器列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AircraftQuery aircraftQuery){
            return success(aircraftService.getAircraftsPage(aircraftQuery));
    }

    /**
    * 获取航空器详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(aircraftService.getInfoById(id));
    }

    /**
    * 新增航空器
    */
    @Log(title = "航空器管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Aircraft aircraft){
        System.out.println(aircraft);
        return toAjax(aircraftService.saveAircraft(aircraft));
    }

    /**
    * 修改航空器
    */
    @Log(title = "航空器管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Aircraft aircraft){
        System.out.println(aircraft);
        return toAjax(aircraftService.updateAircraft(aircraft));
    }

    /**
    * 删除航空器
    */
    @Log(title = "航空器管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(aircraftService.removeBatchByIds(Arrays.asList(ids)));
    }


    /**
     * 导出航空器
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, AircraftQuery aircraftQuery)
    {
        List<Aircraft>  list= aircraftService.getAircraftsList(aircraftQuery);
        ExcelUtil<Aircraft> util = new ExcelUtil<Aircraft>(Aircraft.class);
        util.exportExcel(response, list, "航空器表");
    }

    /**
     * 导出航空器ID
     */
    @PostMapping(value = "/exportById",consumes = "application/json")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<Aircraft>  list= aircraftService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<Aircraft> util = new ExcelUtil<Aircraft>(Aircraft.class);
        util.exportExcel(response, list, "航空器表");
    }

    /**
     * 导出航空器ID
     */
//    @PostMapping("/exportById")
//    public void exportById(HttpServletResponse response, @PathVariable("ids") String[] ids)
//    {
//        List<Aircraft>  list= aircraftService.getBaseMapper().selectBatchIds(Arrays.asList(ids));
//        ExcelUtil<Aircraft> util = new ExcelUtil<Aircraft>(Aircraft.class);
//        util.exportExcel(response, list, "航空器表");
//    }

    /**
     * 导入航空器
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<Aircraft> util = new ExcelUtil<Aircraft>(Aircraft.class);
        List<Aircraft> aircraftList = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = aircraftService.importAircraft(aircraftList, updateSupport, operName);

        return AjaxResult.success(message);
    }

    /**
     * 导出航空器表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<Aircraft> util = new ExcelUtil<Aircraft>(Aircraft.class);
        util.importTemplateExcel(response, "航空器表");
    }



}
