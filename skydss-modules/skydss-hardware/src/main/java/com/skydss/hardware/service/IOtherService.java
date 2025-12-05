package com.skydss.hardware.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.hardware.domain.entity.OtherEntity;
import com.skydss.hardware.domain.form.OtherAddForm;
import com.skydss.hardware.domain.form.OtherQueryForm;
import com.skydss.hardware.domain.form.OtherUpdateForm;
import com.skydss.hardware.domain.vo.OtherVO;

import java.util.List;


/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
public interface IOtherService extends IService<OtherEntity> {

    IPage<OtherVO> list(OtherQueryForm otherForm);

    String add(OtherAddForm otherForm, Long userId);

    String update(OtherUpdateForm otherForm, Long userId);

    String updateStatus(Integer id, Integer status, Long userId);

    Boolean checkSn(String sn);

    List<String> getAllBrands();

    List<String> getAllModels();
}