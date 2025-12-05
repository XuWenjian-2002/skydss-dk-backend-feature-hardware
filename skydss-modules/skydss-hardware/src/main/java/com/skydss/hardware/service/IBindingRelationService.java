package com.skydss.hardware.service;

import com.skydss.hardware.domain.enums.DeviceTypeEnum;
import com.skydss.hardware.domain.form.BindDeviceForm;
import com.skydss.hardware.domain.entity.BindingRelationEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.hardware.domain.form.UnbindDeviceForm;
import com.skydss.hardware.domain.vo.DroneWithBindDeviceVo;

import java.util.List;

/**
 * 无人机与其他设备绑定关系
 *
 * @author yjh 
 * @since 2025-06-18
 */
public interface IBindingRelationService extends IService<BindingRelationEntity> {

    String bindDevices(BindDeviceForm bindDeviceForm, Long userid);

    String unbindDevices(UnbindDeviceForm unbindDeviceForm, Long userid);

    List<DroneWithBindDeviceVo> listDroneWithBindDevices(List<Integer> droneIds);

    List<?> listUnboundDevices(DeviceTypeEnum deviceType);
}