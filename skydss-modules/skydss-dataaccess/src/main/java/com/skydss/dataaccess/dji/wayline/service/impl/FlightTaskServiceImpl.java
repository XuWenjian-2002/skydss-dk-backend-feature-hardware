package com.skydss.dataaccess.dji.wayline.service.impl;

import com.dji.sdk.cloudapi.device.ExitWaylineWhenRcLostEnum;
import com.dji.sdk.cloudapi.wayline.*;
import com.dji.sdk.cloudapi.wayline.api.AbstractWaylineService;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.events.TopicEventsRequest;
import com.dji.sdk.mqtt.events.TopicEventsResponse;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.dataaccess.common.error.CommonErrorEnum;
import com.skydss.dataaccess.component.mqtt.model.EventsReceiver;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.media.service.IMediaRedisService;
import com.skydss.dataaccess.dji.wayline.model.dto.ConditionalWaylineJobKey;
import com.skydss.dataaccess.dji.wayline.model.dto.WaylineJobDTO;
import com.skydss.dataaccess.dji.wayline.model.dto.WaylineTaskConditionDTO;
import com.skydss.dataaccess.dji.wayline.model.enums.WaylineErrorCodeEnum;
import com.skydss.dataaccess.dji.wayline.model.enums.WaylineJobStatusEnum;
import com.skydss.dataaccess.dji.wayline.model.param.CreateJobParam;
import com.skydss.dataaccess.dji.wayline.model.param.UpdateJobParam;
import com.skydss.dataaccess.dji.wayline.service.IFlightTaskService;
import com.skydss.dataaccess.dji.wayline.service.IWaylineFileService;
import com.skydss.dataaccess.dji.wayline.service.IWaylineJobService;
import com.skydss.dataaccess.dji.wayline.service.IWaylineRedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URL;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @version 1.1
 */
@Service
@Slf4j
public class FlightTaskServiceImpl extends AbstractWaylineService implements IFlightTaskService {

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private IWebSocketMessageService websocketMessageService;

    @Autowired
    private IWaylineJobService waylineJobService;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    @Autowired
    private IWaylineRedisService waylineRedisService;

    @Autowired
    private IMediaRedisService mediaRedisService;

    @Autowired
    private IWaylineFileService waylineFileService;

    @Autowired
    private SDKWaylineService abstractWaylineService;

    @Autowired
    private DjiRedisService djiRedisService;

    @Scheduled(initialDelay = 10, fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void checkScheduledJob() {
        Object jobIdValue = djiRedisService.zGetMin(RedisConst.WAYLINE_JOB_TIMED_EXECUTE);
        if (Objects.isNull(jobIdValue)) {
            return;
        }
        log.info("Check the timed tasks of the wayline. {}", jobIdValue);
        // format: {workspace_id}:{dock_sn}:{job_id}
        String[] jobArr = String.valueOf(jobIdValue).split(RedisConst.DELIMITER);
        double time = djiRedisService.zScore(RedisConst.WAYLINE_JOB_TIMED_EXECUTE, jobIdValue);
        long now = System.currentTimeMillis();
        int offset = 30_000;

        // Expired tasks are deleted directly.
        if (time < now - offset) {
            djiRedisService.zRemove(RedisConst.WAYLINE_JOB_TIMED_EXECUTE, jobIdValue);
            waylineJobService.updateJob(WaylineJobDTO.builder()
                    .jobId(jobArr[2])
                    .status(WaylineJobStatusEnum.FAILED.getVal())
                    .executeTime(LocalDateTime.now())
                    .completedTime(LocalDateTime.now())
                    .code(HttpStatus.SC_REQUEST_TIMEOUT).build());
            return;
        }

        if (now <= time && time <= now + offset) {
            try {
                this.executeFlightTask(jobArr[0], jobArr[2]);
            } catch (Exception e) {
                log.info("The scheduled task delivery failed.");
                waylineJobService.updateJob(WaylineJobDTO.builder()
                        .jobId(jobArr[2])
                        .status(WaylineJobStatusEnum.FAILED.getVal())
                        .executeTime(LocalDateTime.now())
                        .completedTime(LocalDateTime.now())
                        .code(HttpStatus.SC_INTERNAL_SERVER_ERROR).build());
            } finally {
                djiRedisService.zRemove(RedisConst.WAYLINE_JOB_TIMED_EXECUTE, jobIdValue);
            }
        }
    }

    @Scheduled(initialDelay = 10, fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void prepareConditionJob() {
        Optional<ConditionalWaylineJobKey> jobKeyOpt = waylineRedisService.getNearestConditionalWaylineJob();
        if (jobKeyOpt.isEmpty()) {
            return;
        }
        ConditionalWaylineJobKey jobKey = jobKeyOpt.get();
        log.info("Check the conditional tasks of the wayline. {}", jobKey.toString());
        // format: {workspace_id}:{dock_sn}:{job_id}
        double time = waylineRedisService.getConditionalWaylineJobTime(jobKey);
        long now = System.currentTimeMillis();
        // prepare the task one day in advance.
        int offset = 86_400_000;

        if (now + offset < time) {
            return;
        }

        WaylineJobDTO job = WaylineJobDTO.builder()
                .jobId(jobKey.getJobId())
                .status(WaylineJobStatusEnum.FAILED.getVal())
                .executeTime(LocalDateTime.now())
                .completedTime(LocalDateTime.now())
                .code(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
        try {
            Optional<WaylineJobDTO> waylineJobOpt = waylineRedisService.getConditionalWaylineJob(jobKey.getJobId());
            if (waylineJobOpt.isEmpty()) {
                job.setCode(CommonErrorEnum.REDIS_DATA_NOT_FOUND.getCode());
                waylineJobService.updateJob(job);
                waylineRedisService.removePrepareConditionalWaylineJob(jobKey);
                return;
            }
            WaylineJobDTO waylineJob = waylineJobOpt.get();

            HttpResultResponse result = this.publishOneFlightTask(waylineJob);
            waylineRedisService.removePrepareConditionalWaylineJob(jobKey);

            if (HttpResultResponse.CODE_SUCCESS == result.getCode()) {
                return;
            }

            // If the end time is exceeded, no more retries will be made.
            waylineRedisService.delConditionalWaylineJob(jobKey.getJobId());
            if (waylineJob.getEndTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() - RedisConst.WAYLINE_JOB_BLOCK_TIME * 1000 < now) {
                return;
            }

            // Retry if the end time has not been exceeded.
            this.retryPrepareJob(jobKey, waylineJob);

        } catch (Exception e) {
            log.info("Failed to prepare the conditional task.");
            waylineJobService.updateJob(job);
        }

    }

    /**
     * 根据任务类型填充即时任务的时间参数
     * 当任务类型为即时任务时，将当前时间设置为任务执行时间
     * 此方法仅在任务类型为即时任务时执行操作，否则直接返回
     *
     * @param param 创建作业的参数对象，包含任务类型等信息
     */
    private void fillImmediateTime(CreateJobParam param) {
        // 检查任务类型是否为即时任务，如果不是，则直接返回
        if (TaskTypeEnum.IMMEDIATE != param.getTaskType()) {
            return;
        }
        // 获取当前时间戳（单位：秒），用于设置即时任务的执行时间
        long now = System.currentTimeMillis() / 1000;
        // 设置任务执行的天数列表，对于即时任务，仅包含当前时间
        param.setTaskDays(List.of(now));
        // 设置任务执行的周期列表，对于即时任务，仅包含当前时间作为一个周期
        param.setTaskPeriods(List.of(List.of(now)));
    }


    private void addConditions(WaylineJobDTO waylineJob, CreateJobParam param, Long beginTime, Long endTime) {
        if (TaskTypeEnum.CONDITIONAL != param.getTaskType()) {
            return;
        }

        waylineJob.setConditions(
                WaylineTaskConditionDTO.builder()
                        .executableConditions(Objects.nonNull(param.getMinStorageCapacity()) ?
                                new ExecutableConditions().setStorageCapacity(param.getMinStorageCapacity()) : null)
                        .readyConditions(new ReadyConditions()
                                .setBatteryCapacity(param.getMinBatteryCapacity())
                                .setBeginTime(beginTime)
                                .setEndTime(endTime))
                        .build());

        waylineRedisService.setConditionalWaylineJob(waylineJob);
        // key: wayline_job_condition, value: {workspace_id}:{dock_sn}:{job_id}
        boolean isAdd = waylineRedisService.addPrepareConditionalWaylineJob(waylineJob);
        if (!isAdd) {
            throw new RuntimeException("Failed to create conditional job.");
        }
    }

    /**
     * 根据指定的参数和用户信息发布飞行任务。
     *
     * @param param       创建任务的参数，包括任务详情和调度信息。
     * @return 返回发布飞行任务的结果。
     * @throws SQLException 如果创建航线任务失败，则抛出SQL异常。
     */
    @Override
    public HttpResultResponse publishFlightTask(CreateJobParam param) throws SQLException {
        // 如果任务类型为立即执行，则填充当前时间作为执行时间。
        fillImmediateTime(param);

        // 遍历每个任务日期。
        for (Long taskDay : param.getTaskDays()) {
            // 将任务日期转换为本地日期。
            LocalDate date = LocalDate.ofInstant(Instant.ofEpochSecond(taskDay), ZoneId.systemDefault());

            // 遍历每个任务时间段。
            for (List<Long> taskPeriod : param.getTaskPeriods()) {
                // 计算任务开始时间（毫秒）。
                long beginTime = LocalDateTime.of(date, LocalTime.ofInstant(Instant.ofEpochSecond(taskPeriod.get(0)), ZoneId.systemDefault()))
                        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

                // 计算任务结束时间（毫秒），如果时间段只有一个时间点，则结束时间等于开始时间。
                long endTime = taskPeriod.size() > 1 ?
                        LocalDateTime.of(date, LocalTime.ofInstant(Instant.ofEpochSecond(taskPeriod.get(1)), ZoneId.systemDefault()))
                                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() : beginTime;

                // 如果任务类型不是立即执行且结束时间早于当前时间，则跳过此任务。
                if (TaskTypeEnum.IMMEDIATE != param.getTaskType() && endTime < System.currentTimeMillis()) {
                    continue;
                }

                // 创建航线任务。
                Optional<WaylineJobDTO> waylineJobOpt = waylineJobService.createWaylineJob(param, "skydss", "test", beginTime, endTime);
                if (waylineJobOpt.isEmpty()) {
                    throw new SQLException("Failed to create wayline job.");
                }
                WaylineJobDTO waylineJob = waylineJobOpt.get();

                // 如果任务类型为条件任务，则添加任务条件到任务参数中。
                addConditions(waylineJob, param, beginTime, endTime);

                // 发布单个飞行任务。
                HttpResultResponse response = this.publishOneFlightTask(waylineJob);
                if (HttpResultResponse.CODE_SUCCESS != response.getCode()) {
                    return response;
                }
            }
        }

        // 所有任务发布成功后返回成功结果。
        return HttpResultResponse.success();
    }


    /**
     * 发布单次飞行任务.
     *
     * @param waylineJob 飞行任务的详细信息，包括任务类型、设备SN、工作空间ID等.
     * @return HttpResultResponse对象，包含任务发布的结果信息.
     * @throws SQLException 如果在处理数据库操作时发生错误.
     */
    public HttpResultResponse publishOneFlightTask(WaylineJobDTO waylineJob) throws SQLException {
        // 检查设备是否在线.
        boolean isOnline = deviceRedisService.checkDeviceOnline(waylineJob.getDockSn());
        if (!isOnline) {
            throw new RuntimeException("Dock is offline.");
        }

        // 下发任务
        boolean isSuccess = this.prepareFlightTask(waylineJob);
        if (!isSuccess) {
            return HttpResultResponse.error("Failed to prepare job.");
        }

        // 根据任务类型执行相应的操作 {"0":"立即任务","1":"定时任务","2":"条件任务"}
        // 发出立即任务执行命令。
        //立即任务
        if (TaskTypeEnum.IMMEDIATE == waylineJob.getTaskType()) {
            if (!executeFlightTask(waylineJob.getWorkspaceId(), waylineJob.getJobId())) {
                return HttpResultResponse.error("Failed to execute job.");
            }
        }

        // 处理定时任务
        if (TaskTypeEnum.TIMED == waylineJob.getTaskType()) {
            // 使用Redis的有序集合数据结构存储定时任务信息，以便于后续的执行和管理.
            // key: wayline_job_timed, value: {workspace_id}:{dock_sn}:{job_id}
            boolean isAdd = djiRedisService.zAdd(RedisConst.WAYLINE_JOB_TIMED_EXECUTE,
                    waylineJob.getWorkspaceId() + RedisConst.DELIMITER + waylineJob.getDockSn() + RedisConst.DELIMITER + waylineJob.getJobId(),
                    //将任务的开始时间转换为毫秒级时间戳作为分数（score）分数越小，排名越靠前
                    waylineJob.getBeginTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
            if (!isAdd) {
                return HttpResultResponse.error("Failed to create scheduled job.");
            }
        }

        // 返回任务发布成功的结果.
        return HttpResultResponse.success();
    }

    /**
     * 下发任务
     *
     * @param waylineJob 航线作业详细信息，包含准备飞行任务所需的各种参数
     * @return 返回一个布尔值，表示飞行任务是否准备成功
     * @throws SQLException 如果无法获取航线文件或出现数据库相关错误
     */
    private Boolean prepareFlightTask(WaylineJobDTO waylineJob) throws SQLException {
        // 获取航路线文件
        Optional<GetWaylineListResponse> waylineFile = waylineFileService.getWaylineByWaylineId(waylineJob.getWorkspaceId(), waylineJob.getFileId());
        if (waylineFile.isEmpty()) {
            throw new SQLException("Wayline file doesn't exist.");
        }

        // 获取文件url
        URL url = waylineFileService.getObjectUrl(waylineJob.getWorkspaceId(), waylineFile.get().getId());

        // 构建飞行任务下发请求
        FlighttaskPrepareRequest flightTask = new FlighttaskPrepareRequest()
                .setFlightId(waylineJob.getJobId())
                .setExecuteTime(waylineJob.getBeginTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                .setTaskType(waylineJob.getTaskType())
                .setWaylineType(waylineJob.getWaylineType())
                .setRthAltitude(waylineJob.getRthAltitude())
                .setOutOfControlAction(waylineJob.getOutOfControlAction())
                .setExitWaylineWhenRcLost(ExitWaylineWhenRcLostEnum.EXECUTE_RC_LOST_ACTION)
                .setFile(new FlighttaskFile()
                        .setUrl(url.toString())
                        .setFingerprint(waylineFile.get().getSign()));

        // 如果是条件任务，设置任务条件
        if (TaskTypeEnum.CONDITIONAL == waylineJob.getTaskType()) {
            if (Objects.isNull(waylineJob.getConditions())) {
                throw new IllegalArgumentException();
            }
            flightTask.setReadyConditions(waylineJob.getConditions().getReadyConditions());
            flightTask.setExecutableConditions(waylineJob.getConditions().getExecutableConditions());
        }

        // 调用SDK服务下发任务
        TopicServicesResponse<ServicesReplyData> serviceReply = abstractWaylineService.flighttaskPrepare(
                SDKManager.getDeviceSDK(waylineJob.getDockSn()), flightTask);
        // 如果任务下发失败，更新作业状态
        if (!serviceReply.getData().getResult().isSuccess()) {
            log.info("Prepare task ====> Error code: {}", serviceReply.getData().getResult());
            waylineJobService.updateJob(WaylineJobDTO.builder()
                    .workspaceId(waylineJob.getWorkspaceId())
                    .jobId(waylineJob.getJobId())
                    .executeTime(LocalDateTime.now())
                    .status(WaylineJobStatusEnum.FAILED.getVal())
                    .completedTime(LocalDateTime.now())
                    .code(serviceReply.getData().getResult().getCode()).build());
            return false;
        }
        return true;
    }

    /**
     * 执行飞行任务
     *
     * @param workspaceId 工作空间ID
     * @param jobId 任务ID
     * @return 任务执行结果，true表示成功，false表示失败
     * @throws IllegalArgumentException 如果任务不存在
     * @throws RuntimeException 如果机场不在线
     */
    @Override
    public Boolean executeFlightTask(String workspaceId, String jobId) {
        // 根据任务ID获取任务信息
        Optional<WaylineJobDTO> waylineJob = waylineJobService.getJobByJobId(workspaceId, jobId);
        if (waylineJob.isEmpty()) {
            throw new IllegalArgumentException("Job doesn't exist.");
        }

        // 检查机场是否在线
        boolean isOnline = deviceRedisService.checkDeviceOnline(waylineJob.get().getDockSn());
        if (!isOnline) {
            throw new RuntimeException("Dock is offline.");
        }

        WaylineJobDTO job = waylineJob.get();

        // 执行飞行任务
        TopicServicesResponse<ServicesReplyData> serviceReply = abstractWaylineService.flighttaskExecute(
                SDKManager.getDeviceSDK(job.getDockSn()), new FlighttaskExecuteRequest().setFlightId(jobId));
        if (!serviceReply.getData().getResult().isSuccess()) {
            // 记录错误日志
            log.info("Execute job ====> Error: {}", serviceReply.getData().getResult());
            // 更新任务状态为失败
            waylineJobService.updateJob(WaylineJobDTO.builder()
                    .jobId(jobId)
                    .executeTime(LocalDateTime.now())
                    .status(WaylineJobStatusEnum.FAILED.getVal())
                    .completedTime(LocalDateTime.now())
                    .code(serviceReply.getData().getResult().getCode()).build());
            // 如果是条件任务且失败原因阻塞，则将任务置为阻塞状态
            if (TaskTypeEnum.CONDITIONAL == job.getTaskType()
                    && WaylineErrorCodeEnum.find(serviceReply.getData().getResult().getCode()).isBlock()) {
                waylineRedisService.setBlockedWaylineJob(job.getDockSn(), jobId);
            }
            return false;
        }

        // 更新任务状态为执行中
        waylineJobService.updateJob(WaylineJobDTO.builder()
                .jobId(jobId)
                .executeTime(LocalDateTime.now())
                .status(WaylineJobStatusEnum.IN_PROGRESS.getVal())
                .build());
        // 将任务置为运行状态
        waylineRedisService.setRunningWaylineJob(job.getDockSn(), EventsReceiver.<FlighttaskProgress>builder().bid(jobId).sn(job.getDockSn()).build());
        return true;
    }

    /**
     * 取消飞行任务
     *
     * @param workspaceId 工作空间的唯一标识符
     * @param jobIds 要取消的作业ID集合
     * @throws IllegalArgumentException 如果任务状态不正确，无法取消
     */
    @Override
    public void cancelFlightTask(String workspaceId, Collection<String> jobIds) {
        // 根据工作空间ID和作业ID集合获取所有待处理的飞行任务
        List<WaylineJobDTO> waylineJobs = waylineJobService.getJobsByConditions(workspaceId, jobIds, WaylineJobStatusEnum.PENDING);

        // 提取作业ID并转换为集合，用于后续的比较操作
        Set<String> waylineJobIds = waylineJobs.stream().map(WaylineJobDTO::getJobId).collect(Collectors.toSet());
        // 检查任务状态是否正确。
        boolean isErr = !jobIds.removeAll(waylineJobIds) || !jobIds.isEmpty() ;
        // 如果状态不正确，抛出异常提示用户
        if (isErr) {
            throw new IllegalArgumentException("These tasks have an incorrect status and cannot be canceled. " + Arrays.toString(jobIds.toArray()));
        }

        // 按dock sn分组job id。
        Map<String, List<String>> dockJobs = waylineJobs.stream()
                .collect(Collectors.groupingBy(WaylineJobDTO::getDockSn,
                        Collectors.mapping(WaylineJobDTO::getJobId, Collectors.toList())));
        // 遍历每个机场及其对应的作业ID列表，发布取消任务的通知
        dockJobs.forEach((dockSn, idList) -> this.publishCancelTask(workspaceId, dockSn, idList));

    }

    /**
     * 取消已下发但尚未执行的dock任务。
     *
     * @param workspaceId 工作空间ID
     * @param dockSn 设备序列号
     * @param jobIds 要取消的任务ID列表
     */
    public void publishCancelTask(String workspaceId, String dockSn, List<String> jobIds) {
        // 检查设备是否在线
        boolean isOnline = deviceRedisService.checkDeviceOnline(dockSn);
        if (!isOnline) {
            throw new RuntimeException("Dock is offline.");
        }

        // 调用SDK取消任务，并检查取消操作是否成功
        TopicServicesResponse<ServicesReplyData> serviceReply = abstractWaylineService.flighttaskUndo(SDKManager.getDeviceSDK(dockSn),
                new FlighttaskUndoRequest().setFlightIds(jobIds));
        if (!serviceReply.getData().getResult().isSuccess()) {
            log.info("Cancel job ====> Error: {}", serviceReply.getData().getResult());
            throw new RuntimeException("Failed to cancel the wayline job of " + dockSn);
        }

        // 更新任务状态为取消，并从Redis中移除相关任务定时执行信息
        for (String jobId : jobIds) {
            waylineJobService.updateJob(WaylineJobDTO.builder()
                    .workspaceId(workspaceId)
                    .jobId(jobId)
                    .status(WaylineJobStatusEnum.CANCEL.getVal())
                    .completedTime(LocalDateTime.now())
                    .build());
            djiRedisService.zRemove(RedisConst.WAYLINE_JOB_TIMED_EXECUTE, workspaceId + RedisConst.DELIMITER + dockSn + RedisConst.DELIMITER + jobId);
        }
    }

    @Override
    /**
     * 更新航线任务状态
     *
     * @param workspaceId 工作空间ID，用于定位作业所属的工作空间
     * @param jobId 作业ID，用于唯一标识要更新的作业
     * @param param 包含要更新作业状态的参数，包括新的状态值
     * @throws RuntimeException 如果作业不存在或作业状态不允许进行更新操作
     */
    public void updateJobStatus(String workspaceId, String jobId, UpdateJobParam param) {
        // 根据作业ID获取作业信息如果作业不存在，则抛出异常
        Optional<WaylineJobDTO> waylineJobOpt = waylineJobService.getJobByJobId(workspaceId, jobId);
        if (waylineJobOpt.isEmpty()) {
            throw new RuntimeException("The job does not exist.");
        }
        WaylineJobDTO waylineJob = waylineJobOpt.get();

        // 获取作业当前的状态如果作业处于结束状态或待执行状态，则不允许进行操作，并抛出异常
        WaylineJobStatusEnum statusEnum = waylineJobService.getWaylineState(waylineJob.getDockSn());
        if (statusEnum.getEnd() || WaylineJobStatusEnum.PENDING == statusEnum) {
            throw new RuntimeException("The wayline job status does not match, and the operation cannot be performed.");
        }

        // 根据用户输入的新状态，执行相应的操作
        switch (param.getStatus()) {
            case PAUSE:
                // 如果新状态为暂停，则调用pauseJob方法来暂停航线任务
                pauseJob(workspaceId, waylineJob.getDockSn(), jobId, statusEnum);
                break;
            case RESUME:
                // 如果新状态为恢复，则调用resumeJob方法来恢复航线任务
                resumeJob(workspaceId, waylineJob.getDockSn(), jobId, statusEnum);
                break;
        }
    }

    /**
     * 暂停航线任务
     *
     * @param workspaceId 工作空间ID，用于标识工作空间
     * @param dockSn 设备序列号，用于标识特定的设备
     * @param jobId 航线任务ID，用于标识需要暂停的任务
     * @param statusEnum 任务状态枚举，用于表示任务的当前状态
     */
    private void pauseJob(String workspaceId, String dockSn, String jobId, WaylineJobStatusEnum statusEnum) {
        // 检查任务是否已经处于暂停状态
        if (WaylineJobStatusEnum.PAUSED == statusEnum && jobId.equals(waylineRedisService.getPausedWaylineJobId(dockSn))) {
            waylineRedisService.setPausedWaylineJob(dockSn, jobId);
            return;
        }

        // 调用SDK进行航线任务暂停
        TopicServicesResponse<ServicesReplyData> reply = abstractWaylineService.flighttaskPause(SDKManager.getDeviceSDK(dockSn));
        // 如果暂停失败，抛出异常
        if (!reply.getData().getResult().isSuccess()) {
            throw new RuntimeException("Failed to pause wayline job. Error: " + reply.getData().getResult());
        }
        // 删除正在运行的任务状态，并设置为已暂停状态
        waylineRedisService.delRunningWaylineJob(dockSn);
        waylineRedisService.setPausedWaylineJob(dockSn, jobId);
    }

    /**
     * 恢复航线作业
     *
     * @param workspaceId 工作空间ID，用于标识特定的工作空间
     * @param dockSn 设备序列号，用于标识特定的设备
     * @param jobId 作业ID，用于标识特定的航线作业
     * @param statusEnum 作业状态枚举，表示作业的当前状态
     * @throws RuntimeException 如果恢复作业失败，则抛出运行时异常
     */
    private void resumeJob(String workspaceId, String dockSn, String jobId, WaylineJobStatusEnum statusEnum) {
        // 获取当前正在进行的作业数据
        Optional<EventsReceiver<FlighttaskProgress>> runningDataOpt = waylineRedisService.getRunningWaylineJob(dockSn);

        // 如果作业状态为进行中且作业ID匹配，则更新正在进行的作业信息
        if (WaylineJobStatusEnum.IN_PROGRESS == statusEnum && jobId.equals(runningDataOpt.map(EventsReceiver::getSn).get())) {
            waylineRedisService.setRunningWaylineJob(dockSn, runningDataOpt.get());
            return;
        }

        // 航线任务恢复
        TopicServicesResponse<ServicesReplyData> reply = abstractWaylineService.flighttaskRecovery(SDKManager.getDeviceSDK(dockSn));

        // 如果恢复航线任务失败，则抛出异常
        if (!reply.getData().getResult().isSuccess()) {
            throw new RuntimeException("Failed to resume wayline job. Error: " + reply.getData().getResult());
        }

        // 更新正在进行的航线任务信息，并删除暂停的航线任务信息
        runningDataOpt.ifPresent(runningData -> waylineRedisService.setRunningWaylineJob(dockSn, runningData));
        waylineRedisService.delPausedWaylineJob(dockSn);
    }

    @Override
    public void retryPrepareJob(ConditionalWaylineJobKey jobKey, WaylineJobDTO waylineJob) {
        Optional<WaylineJobDTO> childJobOpt = waylineJobService.createWaylineJobByParent(jobKey.getWorkspaceId(), jobKey.getJobId());
        if (childJobOpt.isEmpty()) {
            log.error("Failed to create wayline job.");
            return;
        }

        WaylineJobDTO newJob = childJobOpt.get();
        newJob.setBeginTime(LocalDateTime.now().plusSeconds(RedisConst.WAYLINE_JOB_BLOCK_TIME));
        boolean isAdd = waylineRedisService.addPrepareConditionalWaylineJob(newJob);
        if (!isAdd) {
            log.error("Failed to create wayline job. {}", newJob.getJobId());
            return;
        }

        waylineJob.setJobId(newJob.getJobId());
        waylineRedisService.setConditionalWaylineJob(waylineJob);
    }

    /**
     * 处理任务就绪通知
     *
     * @param response 包含飞行任务就绪信息的请求
     * @param headers 消息头信息
     * @return 返回执行结果的响应对象，如果执行失败或条件不满足，则返回null或空响应对象
     */
    @Override
    public TopicEventsResponse<MqttReply> flighttaskReady(TopicEventsRequest<FlighttaskReady> response, MessageHeaders headers) {
        // 获取就绪任务ID列表
        List<String> flightIds = response.getData().getFlightIds();

        // 记录就绪任务列表信息
        log.info("ready task list：{}", Arrays.toString(flightIds.toArray()) );
        // 检查条件任务阻塞状态。
        String blockedId = waylineRedisService.getBlockedWaylineJobId(response.getGateway());
        // 如果没有阻塞任务ID，则直接返回null
        if (!StringUtils.hasText(blockedId)) {
            return null;
        }

        // 获取在线设备信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(response.getGateway());
        // 如果设备不在线，则直接返回null
        if (deviceOpt.isEmpty()) {
            return null;
        }
        DeviceDTO device = deviceOpt.get();

        try {
            // 遍历就绪任务列表
            for (String jobId : flightIds) {
                // 执行飞行任务
                boolean isExecute = this.executeFlightTask(device.getWorkspaceId(), jobId);
                // 如果任务执行失败，则直接返回null
                if (!isExecute) {
                    return null;
                }
                // 检查条件任务是否过期
                Optional<WaylineJobDTO> waylineJobOpt = waylineRedisService.getConditionalWaylineJob(jobId);
                if (waylineJobOpt.isEmpty()) {
                    log.info("The conditional job has expired and will no longer be executed.");
                    return new TopicEventsResponse<>();
                }
                WaylineJobDTO waylineJob = waylineJobOpt.get();
                // 重试准备任务
                this.retryPrepareJob(new ConditionalWaylineJobKey(device.getWorkspaceId(), response.getGateway(), jobId), waylineJob);
                return new TopicEventsResponse<>();
            }
        } catch (Exception e) {
            // 记录任务执行失败错误
            log.error("Failed to execute conditional task.");
            e.printStackTrace();
        }
        return new TopicEventsResponse<>();
    }
}
