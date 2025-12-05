package com.skydss.media.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skydss.media.domain.entity.MediaFileEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 媒体文件/文件夹表Mapper
 * @author yuejh
 * @since 2025-08-27
 */
@Mapper
public interface MediaFileMapper extends BaseMapper<MediaFileEntity> {

}