package com.skydss.hardware.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.hardware.domain.entity.TypeEntity;
import com.skydss.hardware.domain.form.TypeAddForm;
import com.skydss.hardware.domain.form.TypeQueryForm;
import com.skydss.hardware.domain.form.TypeUpdateForm;
import com.skydss.hardware.domain.vo.TypeVO;

import java.util.List;
import java.util.Map;


/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
public interface ITypeService extends IService<TypeEntity> {

    List<String> parentList();

    IPage<TypeVO> list(TypeQueryForm typeForm);

    String add(TypeAddForm typeForm, Long userId);

    String update(TypeUpdateForm typeForm, Long userId);

    String updateStatus(Integer id, Integer status, Long userId);

    String getParentTypeName(Long typeId);

    Map<Integer, String> getTypeNameMap();
}