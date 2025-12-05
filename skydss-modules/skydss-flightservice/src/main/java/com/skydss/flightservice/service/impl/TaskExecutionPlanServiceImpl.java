package com.skydss.flightservice.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.flightservice.domain.dto.*;
import com.skydss.flightservice.domain.entity.ImgUpdateEntity;
import com.skydss.flightservice.domain.entity.MediaFileEntity;
import com.skydss.flightservice.domain.entity.TaskAirlinePointEntity;
import com.skydss.flightservice.domain.entity.TaskExecutionPlanEntity;
import com.skydss.flightservice.domain.enums.TaskExecutionStatuEnum;
import com.skydss.flightservice.domain.enums.TimeRangeEnum;
import com.skydss.flightservice.domain.form.InspectionTasksQueryForm;
import com.skydss.flightservice.domain.form.PointActionForm;
import com.skydss.flightservice.domain.form.TaskExecutionPlanQueryForm;
import com.skydss.flightservice.domain.form.TaskExecutionPlanStatusForm;
import com.skydss.flightservice.domain.vo.*;
import com.skydss.flightservice.mapper.ImgUpdateMapper;
import com.skydss.flightservice.mapper.MediaFileMapper;
import com.skydss.flightservice.mapper.TaskExecutionPlanMapper;
import com.skydss.flightservice.mapper.TelemetryMapper;
import com.skydss.flightservice.service.ITaskExecutionPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.skydss.flightservice.domain.enums.TaskExecutionStatuEnum.*;

/**
 * 任务执行计划，发布时写入，记录任务的执行计划信息
 *
 * @author yjh 
 * @since 2025-07-04
 */
@Slf4j
@Service
public class TaskExecutionPlanServiceImpl extends ServiceImpl<TaskExecutionPlanMapper, TaskExecutionPlanEntity> implements ITaskExecutionPlanService {

    @Autowired
    private TaskExecutionPlanMapper taskExecutionPlanMapper;

    @Autowired
    private TelemetryMapper telemetryMapper;

    @Autowired
    private ImgUpdateMapper imgUpdateMapper;

    @Autowired
    private MediaFileMapper mediaFileMapper;

    @Value("${minio.returnUrl}")
    private String minioReturnUrl;

    @Value("${minio.bucketName}")
    private String minioBucketName;

    @Override
    public List<TaskExecutionPlanVO> selectTaskExecutionPlans(TaskExecutionPlanQueryForm form) {
        return taskExecutionPlanMapper.selectTaskExecutionPlans(form);
    }

    @Override
    public IPage<TaskExecutionPlanVO> selectTaskExecutionPlansPage(TaskExecutionPlanQueryForm form) {
        Page<TaskExecutionPlanVO> page = new Page<>(form.getPage(), form.getSize());
        IPage<TaskExecutionPlanVO> taskExecutionPlansPage = taskExecutionPlanMapper.selectTaskExecutionPlansPage(page, form);
        for (TaskExecutionPlanVO planVO : taskExecutionPlansPage.getRecords()) {
            TaskExecutionStatuEnum statusEnum = TaskExecutionStatuEnum.fromCode(planVO.getStatus());
            // 若状态未匹配到枚举，设置默认描述
            planVO.setStatusDescription(statusEnum != null ? statusEnum.getDescription() : "未知状态");;
        }
        return taskExecutionPlansPage;
    }

    public List<TaskExecutionPlanData> selectTaskExecutionPlanData(LocalDate date, Integer flightServiceTaskId) {
        List<TaskExecutionPlanDTO> taskExecutionPlanDTOS = taskExecutionPlanMapper.selectTaskExecutionPlanDTO(date, flightServiceTaskId);
        return convertToTaskExecutionPlanDataList(taskExecutionPlanDTOS);
    }

    private List<TaskExecutionPlanData> convertToTaskExecutionPlanDataList(List<TaskExecutionPlanDTO> taskExecutionPlanDTOS) {
        List<TaskExecutionPlanData> taskExecutionPlanDatas = new ArrayList<>();
        if (taskExecutionPlanDTOS != null && !taskExecutionPlanDTOS.isEmpty()) {
            for (TaskExecutionPlanDTO taskExecutionPlanDTO : taskExecutionPlanDTOS) {
                // 获取航线数据
                PlanLineData planLineData = getPlanLineData(taskExecutionPlanDTO);
                TaskExecutionPlanData taskExecutionPlanData = new TaskExecutionPlanData();
                taskExecutionPlanData.setTaskExecutionPlanId(taskExecutionPlanDTO.getId());
                taskExecutionPlanData.setPlanExecTime(taskExecutionPlanDTO.getPlanExecTime());
                taskExecutionPlanData.setControlBoxSn(taskExecutionPlanDTO.getControlBoxSn());
                taskExecutionPlanData.setPlanLineData(planLineData);
                taskExecutionPlanDatas.add(taskExecutionPlanData);
            }
        }
        return taskExecutionPlanDatas;
    }

    @Override
    public TaskExecutionDetailVO getTaskExecutionDetails(Integer taskId) {

        TaskExecutionDetailVO taskExecutionDetailVO = taskExecutionPlanMapper.selectTaskExecutionDetailById(taskId);
        if (taskExecutionDetailVO == null) {
            return null;
        }
        TaskExecutionStatuEnum statusEnum = TaskExecutionStatuEnum.fromCode(taskExecutionDetailVO.getStatus());
        // 若状态未匹配到枚举，设置默认描述
        taskExecutionDetailVO.setStatusDescription(statusEnum != null ? statusEnum.getDescription() : "未知状态");;
        taskExecutionDetailVO.getAirline().setMetadata(JSONObject.parseObject(taskExecutionDetailVO.getAirline().getMetadataStr()));

        // 计算飞行时长：实际结束时间减去实际开始时间（单位：分钟）
        if (taskExecutionDetailVO.getActualExecTime() != null && taskExecutionDetailVO.getActualEndTime() != null) {
            long durationMinutes = java.time.Duration.between(
                    taskExecutionDetailVO.getActualExecTime(),
                    taskExecutionDetailVO.getActualEndTime()
            ).toMinutes();
            taskExecutionDetailVO.setFlightDuration(durationMinutes);
        }

        // 查询轨迹点数据(从数据库)获取这个飞行任务对应的飞机在计划执行时间加预计执行时长这个时间范围内的航迹点
        // 数据来源：从库中的 yd_drone_state 表
        // 时间范围：从 planExecTime 到 planExecTime + estimateExecDuration（即 estimateEndTime）
        DynamicDataSourceContextHolder.push("slave"); // 手动切换到从库
        List<TrackPointVO> trackPoints = new ArrayList<>();
        String hangarId = taskExecutionDetailVO.getControlBoxSn() != null 
                ? taskExecutionDetailVO.getControlBoxSn() 
                : (taskExecutionDetailVO.getDrone() != null ? taskExecutionDetailVO.getDrone().getSn() : null);
        // 如果hangarId包含冒号，只取冒号后面的值
        if (hangarId != null && hangarId.contains(":")) {
            hangarId = hangarId.substring(hangarId.indexOf(":") + 1);
        }
        // 确保计划执行时间、预计结束时间（计划执行时间+预计执行时长）和hangarId都不为空
        if (hangarId != null && taskExecutionDetailVO.getPlanExecTime() != null 
                && taskExecutionDetailVO.getEstimateEndTime() != null) {
            // 查询 yd_drone_state 表中的航迹点数据
            trackPoints = telemetryMapper.selectTrackPointsByDroneSnAndTime(
                    hangarId,
                    taskExecutionDetailVO.getPlanExecTime(),
                    taskExecutionDetailVO.getEstimateEndTime()
            );
        }
        taskExecutionDetailVO.setTrackPoints(trackPoints);


        // 查询图片和视频数据(从数据库)
        List<ImgUpdateEntity> mediaList = getImgUpdateEntities(317);
        DynamicDataSourceContextHolder.push("master");

        // 处理照片和视频
        List<PhotoVO> photos = new ArrayList<>();
        List<VideoVO> videoVO = new ArrayList<>();

        for (ImgUpdateEntity media : mediaList) {
            if (media.getType() == 1) { // 图片
                PhotoVO photo =  PhotoVO.builder()
                        .id(media.getId())
                        .timestamp(media.getTimestamp())
                        .imgUrl(media.getImgUrl())
                        .imgSize(media.getImgSize())
                        .longitude(media.getLongitude())
                        .latitude(media.getLatitude())
                        .height(media.getHeight())
                        .build();
                photos.add(photo);
            } else if (media.getType() == 3) { // 视频
                VideoVO video = VideoVO.builder()
                        .id(media.getId())
                        .timestamp(media.getTimestamp())
                        .videoUrl(media.getImgUrl())
                        .size(media.getImgSize())
                        .longitude(media.getLongitude())
                        .latitude(media.getLatitude())
                        .height(media.getHeight())
                        .build();

                videoVO.add(video);
            }
        }

        taskExecutionDetailVO.setPhotos(photos);
        taskExecutionDetailVO.setVideos(videoVO);
        return taskExecutionDetailVO;
    }

    public String updateTaskExecutionPlanStatus(TaskExecutionPlanStatusForm form) {
        TaskExecutionPlanEntity task = taskExecutionPlanMapper.selectById(form.getId());
        if (task == null) {
            log.warn("尝试更新不存在的任务执行计划，ID: {}", form.getId());
            return "任务执行计划不存在";
        }

        // 终态校验：禁止修改已终结的状态
        Set<Integer> terminalStates = Set.of(
                COMPLETED.getCode(),      // 4 = 已完成
                CANCELED.getCode()
        );
        Integer oldStatus = task.getStatus();
        if (terminalStates.contains(task.getStatus())) {
            log.warn("尝试修改终态任务的状态，任务ID: {}，当前状态: {}", task.getId(), TaskExecutionStatuEnum.fromCode(oldStatus).getDescription());
//            return "终态任务禁止修改（已完成/已取消/异常任务）";
        }


        // 从"待执行"改为"执行中"的状态转换
        if (oldStatus == PENDING.getCode() && form.getStatus() == EXECUTING.getCode()) {
            log.info("任务状态从待执行变为执行中，任务ID: {}", task.getId());
            task.setActualExecTime(LocalDateTime.now());
        }
        if (form.getStatus() == COMPLETED.getCode()) {
            log.info("任务状态变为已完成，任务ID: {}", task.getId());
            task.setActualEndTime(LocalDateTime.now());
        }
        if (form.getStatus() == TASK_EXCEPTION.getCode()) {
            log.info("任务状态变为异常，任务ID: {}",  task.getId());
            task.setActualEndTime(LocalDateTime.now());
        }

        task.setStatus(form.getStatus());
        task.setUpdateTime(LocalDateTime.now());
        task.setNonExecReason(form.getNonCompleteReason());

        log.info("更新任务执行计划状态，任务ID: {}，原状态: {}，新状态: {}，未完成原因: {}",
                task.getId(),
                TaskExecutionStatuEnum.fromCode(oldStatus),
                TaskExecutionStatuEnum.fromCode(form.getStatus()).getDescription(),
                form.getNonCompleteReason()
        );

        if (taskExecutionPlanMapper.updateById(task) <= 0) {
            log.error("更新任务执行计划状态失败");
            return "更新任务执行计划状态失败";
        }
        log.info("更新任务执行计划状态成功");
        return null; // 成功返回null
    }

    @Override
    public IPage<TaskExecutionPlanVO> selectInspectionTasksPage(InspectionTasksQueryForm form) {
        Page<TaskExecutionPlanVO> page = new Page<>(form.getPage(), form.getSize());
        IPage<TaskExecutionPlanVO> inspectionTasksPage = taskExecutionPlanMapper.selectInspectionTasksPage(page, form);
        for (TaskExecutionPlanVO taskExecutionVO : inspectionTasksPage.getRecords()) {
            TaskExecutionStatuEnum statusEnum = TaskExecutionStatuEnum.fromCode(taskExecutionVO.getStatus());
            taskExecutionVO.setStatusDescription(statusEnum != null ? statusEnum.getDescription() : "未知状态");
        }
        return inspectionTasksPage;
    }

    @Override
    public List<TaskExecutionPlanVO> selectTaskExecutionPlansByTimeRange(TimeRangeEnum rangeType) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDateTime = calculateStartDateTime(now, rangeType);

        TaskExecutionPlanQueryForm queryForm = new TaskExecutionPlanQueryForm();
        queryForm.setPlanExecTimeStart(startDateTime);
        queryForm.setPlanExecTimeEnd(now.withHour(23).withMinute(59).withSecond(59));

        List<TaskExecutionPlanVO> taskExecutionPlanVOS = this.selectTaskExecutionPlans(queryForm);

        // 处理状态描述
        for (TaskExecutionPlanVO planVO : taskExecutionPlanVOS) {
            TaskExecutionStatuEnum statusEnum = TaskExecutionStatuEnum.fromCode(planVO.getStatus());
            // 若状态未匹配到枚举，设置默认描述
            planVO.setStatusDescription(statusEnum != null ? statusEnum.getDescription() : "未知状态");
        }

        return taskExecutionPlanVOS;
    }

    @Override
    public TaskExecutionPlanVO selectTaskExecutionPlanByDeviceSn(String deviceSn) {
        List<TaskExecutionPlanVO> taskExecutionPlanVOList = taskExecutionPlanMapper.selectTaskExecutionPlansByBoxSn(deviceSn);

        if (taskExecutionPlanVOList == null || taskExecutionPlanVOList.isEmpty()) {
            return null;
        }
        TaskExecutionPlanVO taskExecutionPlanVO = null;
        // 优先返回状态为"执行中"的任务
        for (TaskExecutionPlanVO taskExecutionPlan : taskExecutionPlanVOList) {
            if (taskExecutionPlan.getStatus() == TaskExecutionStatuEnum.EXECUTING.getCode()) {
                taskExecutionPlanVO = taskExecutionPlan;
                break;
            }
        }
        // 如果没有"执行中"的任务，则返回第一条计划执行时间晚于当前的任务
        if (taskExecutionPlanVO == null) {
            LocalDateTime now = LocalDateTime.now();
            for (TaskExecutionPlanVO taskExecutionPlan : taskExecutionPlanVOList) {
                if (taskExecutionPlan.getPlanExecTime().isAfter(now)) {
                    taskExecutionPlanVO = taskExecutionPlan;
                    break;
                }
            }
        }
        if (taskExecutionPlanVO != null) {
            TaskExecutionStatuEnum statusEnum = TaskExecutionStatuEnum.fromCode(taskExecutionPlanVO.getStatus());
            taskExecutionPlanVO.setStatusDescription(statusEnum != null ? statusEnum.getDescription() : "未知状态");
        }
        return taskExecutionPlanVO;
    }

    @Override
    public ExecutingTaskDetailVO selectExecutingTaskDetailByDroneSn(String droneSn) {
        // 1. 查询执行中任务（status=2）和无人机信息，包含dss_flight_service_task任务信息
        ExecutingTaskDetailVO detailVO = 
                taskExecutionPlanMapper.selectExecutingTaskDetailByDroneSn(droneSn);
        
        if (detailVO == null) {
            return null;
        }

        // 2. 设置状态描述
        TaskExecutionStatuEnum statusEnum = TaskExecutionStatuEnum.fromCode(detailVO.getStatus());
        detailVO.setStatusDescription(statusEnum != null ? statusEnum.getDescription() : "未知状态");

        // 3. 查询关联的媒体文件（照片和视频）
        List<MediaFileEntity> mediaFiles = 
                mediaFileMapper.selectMediaFilesByTaskId(detailVO.getTaskId().longValue());

        // 4. 转换为PhotoVO和VideoVO
        List<PhotoVO> photos = new ArrayList<>();
        List<VideoVO> videos = new ArrayList<>();

        for (MediaFileEntity mediaFile : mediaFiles) {
            // 转换拍摄时间为时间戳（毫秒）
            Long timestamp = null;
            if (mediaFile.getShootTime() != null) {
                timestamp = mediaFile.getShootTime().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
            }
            
            // 构建minio直接访问地址：{returnUrl}/{bucketName}/{storagePath}
            // 格式：http://minio-server:9000/skydss-media-file/storagePath
            String fileUrl = null;
            if (mediaFile.getStoragePath() != null && StringUtils.isNotBlank(mediaFile.getStoragePath())) {
                // 确保storagePath不以/开头，避免URL中出现双斜杠
                String storagePath = mediaFile.getStoragePath().startsWith("/") 
                    ? mediaFile.getStoragePath().substring(1) 
                    : mediaFile.getStoragePath();
                // 构建minio直接访问URL
                String baseUrl = minioReturnUrl.endsWith("/") 
                    ? minioReturnUrl.substring(0, minioReturnUrl.length() - 1) 
                    : minioReturnUrl;
                fileUrl = baseUrl + "/" + minioBucketName + "/" + storagePath;
            }

            if (mediaFile.getFileType() == 1) { // 图片
                PhotoVO photo = PhotoVO.builder()
                        .id(mediaFile.getId())
                        .timestamp(timestamp)
                        .fileName(mediaFile.getFilename())
                        .imgUrl(fileUrl)
                        .imgSize(mediaFile.getFileSize())
                        .longitude(mediaFile.getLongitude() != null 
                            ? java.math.BigDecimal.valueOf(mediaFile.getLongitude()) 
                            : null)
                        .latitude(mediaFile.getLatitude() != null 
                            ? java.math.BigDecimal.valueOf(mediaFile.getLatitude()) 
                            : null)
                        .height(mediaFile.getHeight() != null 
                            ? java.math.BigDecimal.valueOf(mediaFile.getHeight()) 
                            : null)
                        .build();
                photos.add(photo);
            } else if (mediaFile.getFileType() == 2) { // 视频
                VideoVO video = VideoVO.builder()
                        .id(mediaFile.getId())
                        .timestamp(timestamp)
                        .videoUrl(fileUrl)
                        .fileName(mediaFile.getFilename())
                        .size(mediaFile.getFileSize())
                        .longitude(mediaFile.getLongitude() != null 
                            ? java.math.BigDecimal.valueOf(mediaFile.getLongitude()) 
                            : null)
                        .latitude(mediaFile.getLatitude() != null 
                            ? java.math.BigDecimal.valueOf(mediaFile.getLatitude()) 
                            : null)
                        .height(mediaFile.getHeight() != null 
                            ? java.math.BigDecimal.valueOf(mediaFile.getHeight()) 
                            : null)
                        .build();
                videos.add(video);
            }
        }

        detailVO.setPhotos(photos);
        detailVO.setVideos(videos);

        return detailVO;
    }

    @Scheduled(cron = "0 * * * * ?") // 每分钟执行一次
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndHandleTimeoutTasks() {
        log.info("开始检查超时未执行的任务");

        // 计算超时时间：当前时间减去1分钟
        LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(2);
        LocalDateTime now = LocalDateTime.now();
        String exceptionReason = "任务超过计划执行时间未开始，原因未知";

        // 构建查询条件：待执行状态且计划时间已超时
        LambdaQueryWrapper<TaskExecutionPlanEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskExecutionPlanEntity::getStatus, TaskExecutionStatuEnum.PENDING.getCode())
                .le(TaskExecutionPlanEntity::getPlanExecTime, timeoutTime);

        // 查询符合条件的任务ID列表
        List<Long> timeoutTaskIds = taskExecutionPlanMapper.selectObjs(queryWrapper)
                .stream()
                .map(obj -> Long.parseLong(obj.toString()))
                .collect(Collectors.toList());

        if (timeoutTaskIds.isEmpty()) {
            log.info("未发现超时未执行的任务");
            return;
        }

        log.info("发现{}个超时未执行的任务，开始批量处理", timeoutTaskIds.size());

        // 构建批量更新条件
        UpdateWrapper<TaskExecutionPlanEntity> updateWrapper = new UpdateWrapper<>();

        updateWrapper.in("id", timeoutTaskIds) //
                // 再次校验状态为待执行，避免并发修改导致的问题
                .eq("status", TaskExecutionStatuEnum.PENDING.getCode())
                .set("status", TaskExecutionStatuEnum.TASK_EXCEPTION.getCode())
                .set("non_exec_reason", exceptionReason)
                .set("update_time", now)
                .set("actual_end_time", now);

        // 执行批量更新
        int updateRows = taskExecutionPlanMapper.update(null, updateWrapper);

        log.info("超时任务批量处理完成，匹配到{}个任务，实际更新{}个任务，任务id如下：{}",
                timeoutTaskIds.size(), updateRows, timeoutTaskIds);
    }
    /**
     * 计算时间范围的起始时间（当天0点）
     */
    private LocalDateTime calculateStartDateTime(LocalDateTime now, TimeRangeEnum rangeType) {
        LocalDateTime start = now;
        switch (rangeType) {
            case DAY:
                start = now.minusDays(0);
                break;
            case WEEK:
                start = now.minusWeeks(1);
                break;
            case MONTH:
                start = now.minusMonths(1);
                break;
            default:
                // 默认取前1天，可根据业务调整
                start = now.minusDays(1);
                break;
        }
        // 统一设置为当天0点0分0秒
        return start.withHour(0).withMinute(0).withSecond(0).withNano(0);
    }

    private List<ImgUpdateEntity> getImgUpdateEntities(Integer taskId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("task_id", taskId);
        return imgUpdateMapper.selectList(queryWrapper);
    }

    private PlanLineData getPlanLineData(TaskExecutionPlanDTO taskExecutionPlanDTO) {
        PlanLineData planLineData = new PlanLineData();
        // 获取航点数据
        List<PointData> points = getPointDataList(taskExecutionPlanDTO);
        planLineData.setPoints(points);

        double lat = taskExecutionPlanDTO.getLat();
        double lng = taskExecutionPlanDTO.getLng();
        HangarPoint hangarPoint = new HangarPoint();
        hangarPoint.setHangarId("");
        hangarPoint.setHangarLng(lng);
        hangarPoint.setHangarLat(lat);
        hangarPoint.setAlternateLng(lng);
        hangarPoint.setAlternateLat(lat);

        planLineData.setTakePoint(hangarPoint);
        planLineData.setLandPoint(hangarPoint);
        TakeOffPoint takeOffPoint = new TakeOffPoint();
        takeOffPoint.setLng(lng);
        takeOffPoint.setLat(lat);
        takeOffPoint.setHeight(0);
        planLineData.setTakeOffPoint(takeOffPoint);
        return planLineData;
    }

    private List<PointData> getPointDataList(TaskExecutionPlanDTO taskExecutionPlanDTO) {
        // 解析航线元数据
        String airlineMetadataStr = taskExecutionPlanDTO.getAirlineMetadata();
        JSONObject airlineMetadataJSONObject = JSONObject.parseObject(airlineMetadataStr);
        List<JSONObject> positions = airlineMetadataJSONObject.getJSONArray("positions").toJavaList(JSONObject.class);

        List<TaskAirlinePointEntity> taskAirlinePoints = taskExecutionPlanDTO.getTaskAirlinePoints();

        // 创建一个Map，用于根据sequence值查找对应的实体
        Map<Integer, TaskAirlinePointEntity> sequenceMap = taskAirlinePoints.stream()
                .collect(Collectors.toMap(TaskAirlinePointEntity::getSequence, entity -> entity));

        // 创建一个PointData列表，用于存储解析后的数据
        List<PointData> points = new ArrayList<>();
        // 遍历positions列表，将每个点转换为PointData对象
        for (int i = 0; i < positions.size(); i++) {
            JSONObject point = positions.get(i);
            Float height = point.getFloat("height");
            Double latitude = point.getDouble("latitude");
            Double longitude = point.getDouble("longitude");

            PointData pointData = new PointData();
            pointData.setLng(longitude);
            pointData.setLat(latitude);
            pointData.setHeight(height);
            pointData.setGroupIndex(i);

            // 通过索引获取对应的sequence值，然后查找对应的实体
            TaskAirlinePointEntity airlinePoint = sequenceMap.get(i + 1);
            if (airlinePoint != null) {
                // 处理找到的航点实体
                pointData.setSpeed(airlinePoint.getSpeed());

                // 处理动作数组
                String actionsJson = airlinePoint.getActions();
                if (StringUtils.isNotBlank(actionsJson)) {
                    List<PointAction> pointActions = new ArrayList<>();
                    // 将JSON字符串解析为List<PointAction>
                    List<PointActionForm> actions = JSON.parseArray(actionsJson, PointActionForm.class);
                    if (actions != null && !actions.isEmpty()) {
                        for (PointActionForm action : actions) {
                            PointAction pointAction = new PointAction();
                            pointAction.setType(action.getTypeCode());
                            pointAction.setParam(action.getParam());
                            pointAction.setWaitTime(action.getWaitTime() == null ? -1 : action.getWaitTime());
                            pointAction.setSpeakInfo(action.getSpeakInfo() == null ? "NULL" : action.getSpeakInfo());
                            pointActions.add(pointAction);
                        }
                        pointData.setActions(pointActions);
                    }
                }
            }
            points.add(pointData);
        }
        return points;
    }

}