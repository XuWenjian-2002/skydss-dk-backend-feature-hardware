package com.skydss.flightservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skydss.flightservice.domain.entity.MediaFileEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 媒体文件Mapper（用于查询dss_media_file表）
 * @author skydss
 * @since 2025-11-13
 */
@Mapper
public interface MediaFileMapper extends BaseMapper<MediaFileEntity> {

    /**
     * 根据任务ID查询媒体文件（照片和视频）
     * @param taskId 任务执行计划ID
     * @return 媒体文件列表
     */
    List<MediaFileEntity> selectMediaFilesByTaskId(@Param("taskId") Long taskId);
}

