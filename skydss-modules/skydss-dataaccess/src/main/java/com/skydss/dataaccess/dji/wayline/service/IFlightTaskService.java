package com.skydss.dataaccess.dji.wayline.service;

import com.dji.sdk.common.HttpResultResponse;
import com.skydss.dataaccess.dji.wayline.model.dto.ConditionalWaylineJobKey;
import com.skydss.dataaccess.dji.wayline.model.dto.WaylineJobDTO;
import com.skydss.dataaccess.dji.wayline.model.param.CreateJobParam;
import com.skydss.dataaccess.dji.wayline.model.param.UpdateJobParam;

import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

/**
 * @version 1.1
 */
public interface IFlightTaskService {


    /**
     * 为机场创建一个航线任务。
     * @param param
     * @return
     */
    HttpResultResponse publishFlightTask(CreateJobParam param) throws SQLException;

    /**
     * 发布单次飞行任务
     * @param waylineJob
     * @return
     * @throws SQLException
     */
    HttpResultResponse publishOneFlightTask(WaylineJobDTO waylineJob) throws SQLException;

    /**
     * 执行飞行任务
     * @param jobId
     * @throws SQLException
     * @return
     */
    Boolean executeFlightTask(String workspaceId, String jobId);

    /**
     * 根据作业id取消飞行任务
     * @param workspaceId
     * @param jobIds
     * @throws SQLException
     */
    void cancelFlightTask(String workspaceId, Collection<String> jobIds);

    /**
     * 取消已下发但尚未执行的dock任务。
     * @param workspaceId
     * @param dockSn
     * @param jobIds
     */
    void publishCancelTask(String workspaceId, String dockSn, List<String> jobIds);

    /**
     * Manually control the execution status of wayline job.
     * 更新航线任务状态
     *
     * @param workspaceId
     * @param jobId
     * @param param
     */
    void updateJobStatus(String workspaceId, String jobId, UpdateJobParam param);

    void retryPrepareJob(ConditionalWaylineJobKey jobKey, WaylineJobDTO waylineJob);
}
