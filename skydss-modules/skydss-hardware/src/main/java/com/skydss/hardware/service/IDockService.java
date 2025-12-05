package com.skydss.hardware.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.hardware.domain.entity.DockEntity;
import com.skydss.hardware.domain.form.DockAddForm;
import com.skydss.hardware.domain.form.DockQueryForm;
import com.skydss.hardware.domain.form.DockUpdateForm;
import com.skydss.hardware.domain.vo.DockVO;

import java.util.List;


/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
public interface IDockService extends IService<DockEntity> {

    IPage<DockVO> list(DockQueryForm dockForm);

    String add(DockAddForm dockForm, Long userId);

    String update(DockUpdateForm dockForm, Long userId);

    String updateStatus(Integer id, Integer status, Long userId);

    Boolean checkSn(String sn);

    List<String> getAllBrands();

    List<String> getAllModels();
}