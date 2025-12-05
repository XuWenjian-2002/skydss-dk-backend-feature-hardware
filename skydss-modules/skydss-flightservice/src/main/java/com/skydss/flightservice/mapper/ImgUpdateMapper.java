package com.skydss.flightservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skydss.flightservice.domain.entity.ImgUpdateEntity;

import java.util.List;

public interface ImgUpdateMapper extends BaseMapper<ImgUpdateEntity> {
    List<ImgUpdateEntity> selectByTaskId(Integer taskId);
}
