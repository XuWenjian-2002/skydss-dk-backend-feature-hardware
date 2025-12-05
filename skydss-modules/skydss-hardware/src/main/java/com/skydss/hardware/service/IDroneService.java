package com.skydss.hardware.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.hardware.domain.entity.DroneEntity;
import com.skydss.hardware.domain.form.DroneAddForm;
import com.skydss.hardware.domain.form.DroneQueryForm;
import com.skydss.hardware.domain.form.DroneUpdateForm;
import com.skydss.hardware.domain.vo.DroneVO;

import java.util.List;


/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
public interface IDroneService extends IService<DroneEntity> {

    IPage<DroneVO> list(DroneQueryForm droneForm);

    String add(DroneAddForm droneForm, Long userId);

    String update(DroneUpdateForm droneForm, Long userId);

    String updateStatus(Integer id, Integer status, Long userId);

    Boolean checkSn(String sn);

    List<String> getAllBrands();

    List<String> getAllModels();
}