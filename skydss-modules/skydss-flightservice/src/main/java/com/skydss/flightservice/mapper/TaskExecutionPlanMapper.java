package com.skydss.flightservice.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skydss.flightservice.domain.dto.TaskExecutionPlanDTO;
import com.skydss.flightservice.domain.entity.TaskExecutionPlanEntity;
import com.skydss.flightservice.domain.form.InspectionTasksQueryForm;
import com.skydss.flightservice.domain.form.TaskExecutionPlanQueryForm;
import com.skydss.flightservice.domain.vo.ExecutingTaskDetailVO;
import com.skydss.flightservice.domain.vo.TaskExecutionDetailVO;
import com.skydss.flightservice.domain.vo.TaskExecutionPlanVO;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
* 任务执行计划，发布时写入，记录任务的执行计划信息
*
* @author yjh 
* @since 2025-07-04
*/
@Mapper
public interface TaskExecutionPlanMapper extends BaseMapper<TaskExecutionPlanEntity> {

    /**
     * 根据无人机ID查询所有任务执行计划
     * @param droneId 无人机ID
     * @return 任务执行计划列表
     */
    List<TaskExecutionPlanEntity> selectTaskExecutionPlanByDroneId(@Param("droneId") Integer droneId);

    /**
     * 查询所有无人机和任务执行计划
     * @return 无人机任务执行计划列表
     */
    List<TaskExecutionPlanEntity> selectAllDronesAndTaskExecutionPlans();

    /**
     * 根据条件查询任务执行计划
     * @param form 查询条件
     * @return 任务执行计划列表
     */
    List<TaskExecutionPlanVO> selectTaskExecutionPlans(@Param("form") TaskExecutionPlanQueryForm form);

    /**
     * 分页查询任务执行计划
     *
     * @param page 分页对象
     * @param form 查询条件
     * @return 分页后的任务执行计划列表
     */
    IPage<TaskExecutionPlanVO> selectTaskExecutionPlansPage(Page<TaskExecutionPlanVO> page, @Param("form") TaskExecutionPlanQueryForm form);

    /**
     * 分页查询巡检任务
     *
     * @param page 分页对象
     * @param form 查询条件
     * @return 分页后的任务执行计划列表
     */
    IPage<TaskExecutionPlanVO> selectInspectionTasksPage(Page<TaskExecutionPlanVO> page, @Param("form")InspectionTasksQueryForm form);

    /**
     * 查询任务执行计划详情
     * @param id 任务执行计划ID
     * @return 任务执行计划详情
     */
    TaskExecutionDetailVO selectTaskExecutionDetailById(Integer id);

    /**
     * 根据日期和飞行服务ID查询任务执行计划
     *
     * @param localDate           日期
     * @param flightServiceTaskId 飞行服务ID
     * @return 任务执行计划列表
     */
    List<TaskExecutionPlanDTO> selectTaskExecutionPlanDTO(@Param("localDate") LocalDate localDate, @Param("flightServiceTaskId") Integer flightServiceTaskId);

    /**
     * 根据无人机SN查询任务执行计划
     * @param boxSn 无人机SN
     * @return 任务执行计划列表
     */
    List<TaskExecutionPlanVO> selectTaskExecutionPlansByBoxSn(@Param("boxSn") String boxSn);

    /**
     * 根据无人机SN码查询执行中任务详情（status为2，包含dss_flight_service_task任务信息、关联的图片和视频信息）
     * @param droneSn 无人机SN码（dss_drone表中的SN号）
     * @return 执行任务详情
     */
    ExecutingTaskDetailVO selectExecutingTaskDetailByDroneSn(@Param("droneSn") String droneSn);
}