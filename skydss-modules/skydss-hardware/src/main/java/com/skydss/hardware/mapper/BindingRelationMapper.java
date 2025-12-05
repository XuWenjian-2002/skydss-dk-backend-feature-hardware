package com.skydss.hardware.mapper;

import com.skydss.hardware.domain.entity.*;
import com.skydss.hardware.domain.vo.DroneWithBindDeviceVo;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* 无人机与其他设备绑定关系
*
* @author yjh 
* @since 2025-06-18
*/
@Mapper
public interface BindingRelationMapper extends BaseMapper<BindingRelationEntity> {

    List<DroneWithBindDeviceVo> listDroneWithBindDevices(@Param("droneIds") List<Integer> droneIds);

    List<DockEntity> listUnboundDocks();

    List<ControlBoxEntity> listUnboundControlBoxes();

    List<PayloadEntity> listUnboundPayloads();
}