package com.skydss.flightservice.controller;


import com.skydss.common.core.utils.PrimaryKeyIdUtils;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.flightservice.domain.entity.Project;
import com.skydss.flightservice.service.IProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目中心
 */
@RestController
@RequestMapping("/project")
public class ProjectController  extends BaseController {

    @Autowired
    private IProjectService projectService;

    /**
     * 查询项目列表
     */
    @PostMapping ("/list")
    public AjaxResult list(@RequestBody(required = false) Project project){
        startPage();
        List<Project> list = projectService.getProjectList(project);
        return success(list);
    }

    /**
     * 新增项目信息
     */
    @PostMapping
    public AjaxResult add(@Validated @RequestBody Project project)
    {
        project.setProjectId(String.valueOf(PrimaryKeyIdUtils.getSysIdWorker().nextId()));
        project.setCreateBy(SecurityUtils.getUsername());
        return toAjax(projectService.insertProject(project));
    }

    @PutMapping
    public AjaxResult edit(@Validated @RequestBody Project project)
    {
        project.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(projectService.updateProject(project));
    }

    @DeleteMapping("/{projectId}")
    public AjaxResult remove(@PathVariable String projectId)
    {
        return toAjax(projectService.deleteProjectId(projectId));
    }

    @PostMapping("/updateStatus")
    public AjaxResult updateStatus(@Validated @RequestBody Project project)
    {
        return toAjax(projectService.updateStatus(project));
    }


}
