package com.skydss.hardware.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.hardware.domain.entity.OtherEntity;
import com.skydss.hardware.domain.entity.PayloadEntity;
import com.skydss.hardware.domain.form.PayloadAddForm;
import com.skydss.hardware.domain.form.PayloadQueryForm;
import com.skydss.hardware.domain.form.PayloadUpdateForm;
import com.skydss.hardware.domain.vo.PayloadVO;
import com.skydss.hardware.mapper.PayloadMapper;
import com.skydss.hardware.service.IPayloadService;
import com.skydss.hardware.service.ITypeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Service
public class PayloadServiceImpl extends ServiceImpl<PayloadMapper, PayloadEntity> implements IPayloadService {

    @Autowired
    private ITypeService typeService;

    @Override
    public IPage<PayloadVO> list(PayloadQueryForm payloadForm) {
        // 分页数据
        IPage<PayloadEntity> page = new Page<>(payloadForm.getPage(), payloadForm.getSize());
        // 查询条件
        LambdaQueryWrapper<PayloadEntity> where = new LambdaQueryWrapper<>();
        where.eq(StringUtils.isNotEmpty(payloadForm.getBrand()), PayloadEntity::getBrand, payloadForm.getBrand())
                .eq(StringUtils.isNotEmpty(payloadForm.getModel()), PayloadEntity::getModel, payloadForm.getModel())
                .like(StringUtils.isNotEmpty(payloadForm.getName()), PayloadEntity::getName, payloadForm.getName())
                .eq(Objects.nonNull(payloadForm.getDateManufacture()), PayloadEntity::getDateManufacture, payloadForm.getDateManufacture())
                .in(!payloadForm.getTypes().isEmpty(), PayloadEntity::getType, payloadForm.getTypes())
                .le(Objects.nonNull(payloadForm.getMaxTemperature()), PayloadEntity::getMaxTemperature, payloadForm.getMaxTemperature())
                .ge(Objects.nonNull(payloadForm.getMinTemperature()), PayloadEntity::getMinTemperature, payloadForm.getMinTemperature())
                .orderByDesc(PayloadEntity::getStatus)
                .orderByDesc(PayloadEntity::getUpdateTime)
                .orderByDesc(PayloadEntity::getCreateTime)
                .orderByAsc(PayloadEntity::getName);
        // 查询结果
        IPage<PayloadEntity> list = this.page(page, where);
        // PayloadEntity to PayloadVO
        Map<Integer, String> typeNameMap = typeService.getTypeNameMap();
        List<PayloadVO> collect = list.getRecords().stream().map(o->{
            String typeName = typeNameMap.getOrDefault(o.getType(), "");
            return new PayloadVO(o,typeName);
        }).collect(Collectors.toList());

        IPage<PayloadVO> result = new Page<>(payloadForm.getPage(), payloadForm.getSize());
        BeanUtils.copyProperties(list, result);
        result.setRecords(collect);
        return result;
    }

    @Override
    public String add(PayloadAddForm payloadForm, Long userId) {
        if (!this.checkSn(payloadForm.getSn())) {
            return "SN码已经存在";
        }

        String typeName = typeService.getParentTypeName(payloadForm.getType().longValue());
        if (!"挂载设备".equals(typeName)) {
            return "设备类型错误";
        }

        PayloadEntity payload = new PayloadEntity();
        BeanUtils.copyProperties(payloadForm, payload);
        String customize = payloadForm.getCustomize().isEmpty() ? null : JSONObject.toJSONString(payloadForm.getCustomize());
        payload.setCustomize(customize);
        payload.setCreateBy(userId);
        payload.setCreateTime(LocalDateTime.now());
        payload.setUpdateBy(userId);
        payload.setUpdateTime(LocalDateTime.now());

        return this.save(payload) ? "" : "数据存储失败";
    }

    @Override
    public String update(PayloadUpdateForm payloadForm, Long userId) {
        PayloadEntity payload = this.getOne(new LambdaQueryWrapper<PayloadEntity>().eq(PayloadEntity::getId, payloadForm.getId()));
        if (Objects.isNull(payload)) {
            return "数据不存在";
        }

        if (!payloadForm.getSn().equals(payload.getSn())) {
            return "SN码不能更新";
        }

        String typeName = typeService.getParentTypeName(payloadForm.getType().longValue());
        if (!"挂载设备".equals(typeName)) {
            return "设备类型错误";
        }

        BeanUtils.copyProperties(payloadForm, payload);
        String customize = payloadForm.getCustomize().isEmpty() ? "" : JSONObject.toJSONString(payloadForm.getCustomize());
        payload.setCustomize(customize);
        payload.setUpdateBy(userId);
        payload.setUpdateTime(LocalDateTime.now());

        return this.updateById(payload) ? "" : "数据更新失败";
    }

    @Override
    public String updateStatus(Integer id, Integer status, Long userId) {
        PayloadEntity payload = this.getOne(new LambdaQueryWrapper<PayloadEntity>().eq(PayloadEntity::getId, id));
        if (Objects.isNull(payload)) {
            return "数据不存在";
        }

        if (payload.getStatus().equals(status)) {
            return "";
        }

        if (status != 1 && status != 0) {
            return "状态数据有误，仅支持启用与停用";
        }

        payload.setStatus(status);
        payload.setUpdateBy(userId);
        payload.setUpdateTime(LocalDateTime.now());

        return this.updateById(payload) ? "" : "状态数据更新失败";
    }

    @Override
    public Boolean checkSn(String sn) {
        LambdaQueryWrapper<PayloadEntity> where = new LambdaQueryWrapper<>();
        where.eq(PayloadEntity::getSn, sn);
        List<PayloadEntity> list = this.list(where);
        return list.isEmpty();
    }

    /**
     * 获取所有挂载设备品牌（去重、非空）
     */
    @Override
    public List<String> getAllBrands() {
        LambdaQueryWrapper<PayloadEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(PayloadEntity::getBrand)
                .isNotNull(PayloadEntity::getBrand)
                .ne(PayloadEntity::getBrand, "")
                .groupBy(PayloadEntity::getBrand)
                .orderByAsc(PayloadEntity::getBrand);
        return listObjs(queryWrapper, o -> (String) o);
    }

    /**
     * 获取所有挂载设备型号（去重、非空）
     */
    @Override
    public List<String> getAllModels() {
        LambdaQueryWrapper<PayloadEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(PayloadEntity::getModel)
                .isNotNull(PayloadEntity::getModel)
                .ne(PayloadEntity::getModel, "")
                .groupBy(PayloadEntity::getModel)
                .orderByAsc(PayloadEntity::getModel);
        return listObjs(queryWrapper, o -> (String) o);
    }
}