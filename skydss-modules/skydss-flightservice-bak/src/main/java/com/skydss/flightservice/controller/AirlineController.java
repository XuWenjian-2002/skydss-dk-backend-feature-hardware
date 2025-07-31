package com.skydss.flightservice.controller;

import com.skydss.common.core.utils.PrimaryKeyIdUtils;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.flightservice.domain.entity.Airline;
import com.skydss.flightservice.domain.entity.AirlineFolder;
import com.skydss.flightservice.domain.entity.Project;
import com.skydss.flightservice.service.IAirlineService;
import com.skydss.flightservice.service.IProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/airline")
public class AirlineController  extends BaseController {

    @Autowired
    private IAirlineService airlineService;
//
//
//    /**
//     * 查询项目列表
//     */
//    @PostMapping("/list")
//    public AjaxResult list(@RequestBody(required = false) Project project){
//        startPage();
//        List<Project> list = projectService.getProjectList(project);
//        return success(list);
//    }
//
//    /**
//     * 新增项目信息
//     */
//    @PostMapping
//    public AjaxResult add(@Validated @RequestBody Project project)
//    {
//        project.setProjectId(String.valueOf(PrimaryKeyIdUtils.getSysIdWorker().nextId()));
//        project.setCreateBy(SecurityUtils.getUsername());
//        return toAjax(projectService.insertProject(project));
//    }
//
//    @PutMapping
//    public AjaxResult edit(@Validated @RequestBody Project project)
//    {
//        project.setUpdateBy(SecurityUtils.getUsername());
//        return toAjax(projectService.updateProject(project));
//    }
//
//    @DeleteMapping("/{projectId}")
//    public AjaxResult remove(@PathVariable String projectId)
//    {
//        return toAjax(projectService.deleteProjectId(projectId));
//    }
//
//    @PostMapping("/updateStatus")
//    public AjaxResult updateStatus(@PathVariable String projectId,String status)
//    {
//        return toAjax(projectService.updateStatus(projectId,status));
//    }

    @GetMapping("/getAirLineByAirlineId/{airlineId}")
    public AjaxResult getAirLineByAirlineId(@PathVariable String airlineId) {
        return success(airlineService.getAirLineByAirlineId(airlineId));
    }

    @PostMapping
    public AjaxResult saveAirLine(@Validated @RequestBody Airline airline) {
        return toAjax(airlineService.insertAirLine(airline));
    }

    /**
     * 查询处理航线库文件夹
     */
    /*@GetMapping("/getFolder/{projectId}")
    public AjaxResult getFolderByProjectId(@PathVariable String projectId) {
        return success(airlineService.getFolderByProjectId(projectId));
    }*/

    /**
     * 新增处理航线库文件夹
     */
    /*@PostMapping("/addFolder")
    public AjaxResult addFolder(@Validated @RequestBody AirlineFolder airlineFolder) {
        return toAjax(airlineService.addFolder(airlineFolder));
    }
*/
    /**
     * 删除处理航线库文件夹
     */
   /* @DeleteMapping("/deleteFolderByAirFolderId/{airlineFolderId}")
    public AjaxResult deleteFolderByAirFolderId(@PathVariable String airlineFolderId) {
        return toAjax(airlineService.deleteFolderByAirFolderId(airlineFolderId));
    }*/

    /**
     * 重命名处理航线库文件夹
     */
//    @PutMapping("/getFolder/{projectId}")
//    public AjaxResult getFolderByProjectId(@PathVariable String projectId) {
//        return success(airlineService.getFolderByProjectId(projectId));
//    }


}
