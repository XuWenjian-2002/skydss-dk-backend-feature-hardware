package com.skydss.flightservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skydss.flightservice.domain.entity.TelemetryEntity;
import com.skydss.flightservice.domain.vo.TrackPointVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TelemetryMapper extends BaseMapper<TelemetryEntity> {

    List<TrackPointVO> selectTrackPointsByTaskId(Integer taskId);

    /**
     * 根据无人机SN码和计划执行时间查询航迹点
     * @param droneSn 无人机SN码
     * @param planExecTime 计划执行时间
     * @param estimateEndTime 预计结束时间
     * @return 航迹点列表
     */
    List<TrackPointVO> selectTrackPointsByDroneSnAndTime(@Param("droneSn") String droneSn, 
                                                          @Param("planExecTime") LocalDateTime planExecTime,
                                                          @Param("estimateEndTime") LocalDateTime estimateEndTime);
}
