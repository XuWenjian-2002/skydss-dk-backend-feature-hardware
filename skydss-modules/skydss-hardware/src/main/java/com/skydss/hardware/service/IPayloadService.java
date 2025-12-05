package com.skydss.hardware.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.hardware.domain.entity.PayloadEntity;
import com.skydss.hardware.domain.form.PayloadAddForm;
import com.skydss.hardware.domain.form.PayloadQueryForm;
import com.skydss.hardware.domain.form.PayloadUpdateForm;
import com.skydss.hardware.domain.vo.PayloadVO;

import java.util.List;


/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
public interface IPayloadService extends IService<PayloadEntity> {

    IPage<PayloadVO> list(PayloadQueryForm payloadForm);

    String add(PayloadAddForm payloadForm, Long userId);

    String update(PayloadUpdateForm payloadForm, Long userId);

    String updateStatus(Integer id, Integer status, Long userId);

    Boolean checkSn(String sn);

    List<String> getAllBrands();

    List<String> getAllModels();
}