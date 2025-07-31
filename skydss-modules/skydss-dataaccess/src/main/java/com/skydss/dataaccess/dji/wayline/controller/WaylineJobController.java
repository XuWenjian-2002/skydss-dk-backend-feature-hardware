package com.skydss.dataaccess.dji.wayline.controller;

import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.PaginationData;
import com.skydss.dataaccess.dji.wayline.model.dto.WaylineJobDTO;
import com.skydss.dataaccess.dji.wayline.model.param.CreateJobParam;
import com.skydss.dataaccess.dji.wayline.model.param.UpdateJobParam;
import com.skydss.dataaccess.dji.wayline.service.IFlightTaskService;
import com.skydss.dataaccess.dji.wayline.service.IWaylineJobService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Set;

/**
 * @version 1.1
 */
@RequestMapping("wayline/workspaces")
@RestController
public class WaylineJobController {

    @Autowired
    private IWaylineJobService waylineJobService;

    @Autowired
    private IFlightTaskService flighttaskService;

    /**
     * 为机场创建一个航线任务。
     * @param request
     * @param param
     * @param workspaceId
     * @return
     * @throws SQLException
     */
    @PostMapping("/{workspace_id}/flight-tasks")
    public HttpResultResponse createJob(HttpServletRequest request, @Valid @RequestBody CreateJobParam param,
                                        @PathVariable(name = "workspace_id") String workspaceId) throws SQLException {
        /*CustomClaim customClaim = (CustomClaim)request.getAttribute(TOKEN_CLAIM);
        customClaim.setWorkspaceId(workspaceId);*/

        return flighttaskService.publishFlightTask(param);
    }

    /**
     * Paginate through all jobs in this workspace.
     * @param page
     * @param pageSize
     * @param workspaceId
     * @return
     */
    @GetMapping("/{workspace_id}/jobs")
    public HttpResultResponse<PaginationData<WaylineJobDTO>> getJobs(@RequestParam(defaultValue = "1") Long page,
                                                                     @RequestParam(name = "page_size", defaultValue = "10") Long pageSize,
                                                                     @PathVariable(name = "workspace_id") String workspaceId) {
        PaginationData<WaylineJobDTO> data = waylineJobService.getJobsByWorkspaceId(workspaceId, page, pageSize);
        return HttpResultResponse.success(data);
    }

    /**
     * 根据作业id取消飞行任务。
     * @param jobIds
     * @param workspaceId
     * @return
     * @throws SQLException
     */
    @DeleteMapping("/{workspace_id}/jobs")
    public HttpResultResponse publishCancelJob(@RequestParam(name = "job_id") Set<String> jobIds,
                                               @PathVariable(name = "workspace_id") String workspaceId) throws SQLException {
        flighttaskService.cancelFlightTask(workspaceId, jobIds);
        return HttpResultResponse.success();
    }

    /**
     * 更新航线任务状态
     *
     * @param workspaceId 工作空间的唯一标识符，用于指定哪个工作空间中的作业需要更新
     * @param jobId 作业的唯一标识符，用于指定需要更新的特定作业
     * @param param 包含更新作业所需信息的参数对象，包括作业的新状态等信息
     *              该参数使用了@Valid注解，表示在调用方法之前会对参数进行校验
     * @return 返回一个表示HTTP响应结果的对象，包含更新操作是否成功的信息
     */
    @PutMapping("/{workspace_id}/jobs/{job_id}")
    public HttpResultResponse updateJobStatus(@PathVariable(name = "workspace_id") String workspaceId,
                                              @PathVariable(name = "job_id") String jobId,
                                              @Valid @RequestBody UpdateJobParam param) {
        flighttaskService.updateJobStatus(workspaceId, jobId, param);
        return HttpResultResponse.success();
    }
}
