package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.manage.entity.Airspace;
import com.skydss.manage.service.IAirspaceService;
import com.skydss.manage.query.AirspaceQuery;
import com.skydss.common.core.web.controller.BaseController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;

/**
* 空域信息 前端控制器
*
* @author yjh
* @date 2024-09-18
*/
@RestController
@RequestMapping("/airspace")
public class AirspaceController extends BaseController{

    @Autowired
    private IAirspaceService airspaceService;

    /**
    * 查询空域信息列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AirspaceQuery airspaceQuery){
        return success(airspaceService.getAirspacesPage(airspaceQuery));
    }

    /**
    * 获取空域信息详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(airspaceService.getInfoById(id));
    }

    /**
    * 新增空域信息
    */
    @Log(title = "空域信息管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Airspace airspace){
        return toAjax(airspaceService.saveAirspace(airspace));
    }

    /**
    * 修改空域信息
    */
    @Log(title = "空域信息管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Airspace airspace){
        return toAjax(airspaceService.updateAirspace(airspace));
    }

    /**
    * 删除空域信息
    */
    @Log(title = "空域信息管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(airspaceService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 获取空域信息列表
     */
    @GetMapping("/getAirspace/{ids}")
    public AjaxResult getInfo(@PathVariable("ids") String[] ids){
        return success(airspaceService.getBaseMapper().selectBatchIds(Arrays.asList(ids)));
    }

    @PostMapping("/upload")
    public AjaxResult handleFile(@RequestParam("file")MultipartFile file) throws IOException {
        airspaceService.handleFile(file);
        return null;

    }
}
