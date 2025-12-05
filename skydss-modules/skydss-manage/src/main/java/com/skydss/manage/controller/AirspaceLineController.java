package com.skydss.manage.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.manage.entity.AirspaceLine;
import com.skydss.manage.query.AirspaceLineQuery;
import com.skydss.manage.service.IAirspaceLineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;

/**
* 航线 前端控制器
*
* @author yjh
* @date 2024-11-26
*/
@RestController
@RequestMapping("/airspaceLine")
public class AirspaceLineController extends BaseController{

    private static final Logger log = LoggerFactory.getLogger(AirspaceLineController.class);

    @Autowired
    private IAirspaceLineService airspaceLineService;

    /**
    * 查询航线列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AirspaceLineQuery airspaceLineQuery){
        return success(airspaceLineService.getAirspaceLinesPage(airspaceLineQuery));
    }

    /**
    * 获取航线详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(airspaceLineService.getInfoById(id));
    }

    /**
    * 新增航线
    */
    @Log(title = "airspace_line管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody AirspaceLine airspaceLine){
        return toAjax(airspaceLineService.saveAirspaceLine(airspaceLine));
    }

    /**
     * 新增航线
     */
    @Log(title = "airspace_line管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public String getAdd(@Validated @RequestBody AirspaceLine airspaceLine){
        log.info("==========进入新增航线==========");
        return airspaceLineService.getSaveAirspaceLine(airspaceLine);
    }

    /**
    * 修改航线
    */
    @Log(title = "airspace_line管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AirspaceLine airspaceLine){
        return toAjax(airspaceLineService.updateAirspaceLine(airspaceLine));
    }

    /**
    * 删除航线
    */
    @Log(title = "airspace_line管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(airspaceLineService.removeBatchByIds(Arrays.asList(ids)));
    }

    @PostMapping("/upload")
    public AjaxResult handleFile(@RequestParam("file") MultipartFile file) throws IOException {
        airspaceLineService.handleFile(file);
        return null;

    }
}
