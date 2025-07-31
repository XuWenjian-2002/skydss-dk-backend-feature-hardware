package com.skydss.hardware.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.hardware.domain.entity.ControlBoxEntity;
import com.skydss.hardware.domain.form.ControlBoxAddForm;
import com.skydss.hardware.domain.form.ControlBoxQueryForm;
import com.skydss.hardware.domain.form.ControlBoxUpdateForm;
import com.skydss.hardware.domain.vo.ControlBoxVO;


/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
public interface IControlBoxService extends IService<ControlBoxEntity> {

    IPage<ControlBoxVO> list(ControlBoxQueryForm controlBoxForm);

    String add(ControlBoxAddForm controlBoxForm, Long userId);

    String update(ControlBoxUpdateForm controlBoxForm, Long userId);

    String updateStatus(Long id, Integer status, Long userId);

}