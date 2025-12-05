package com.skydss.flightservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.flightservice.domain.entity.InspectionEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.flightservice.domain.form.InspectionAddForm;
import com.skydss.flightservice.domain.form.InspectionQueryForm;
import com.skydss.flightservice.domain.form.InspectionForm;
import com.skydss.flightservice.domain.vo.InspectionVO;

import java.util.List;

/**
 * @author yjh
 * @since 2025-06-30
 */
public interface IInspectionService extends IService<InspectionEntity> {

    InspectionVO getInfoById(Integer id);

    IPage<InspectionVO> list(InspectionQueryForm inspectionQueryForm);

    String add(InspectionAddForm inspectionAddForm, Long userId);

    String update(InspectionForm inspectionTempUpdateForm, Long userId);

    String updateStatus(Long id, Integer status, Long userId);

    List<InspectionVO> listAll();

}