package com.skydss.hardware.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.hardware.domain.entity.ControlBoxEntity;
import com.skydss.hardware.domain.form.ControlBoxAddForm;
import com.skydss.hardware.domain.form.ControlBoxQueryForm;
import com.skydss.hardware.domain.form.ControlBoxUpdateForm;
import com.skydss.hardware.domain.vo.ControlBoxVO;
import com.skydss.hardware.mapper.ControlBoxMapper;
import com.skydss.hardware.service.IControlBoxService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Service
public class ControlBoxServiceImpl extends ServiceImpl<ControlBoxMapper, ControlBoxEntity> implements IControlBoxService {

    @Override
    public IPage<ControlBoxVO> list(ControlBoxQueryForm controlBoxForm) {
        // 分页数据
        IPage<ControlBoxEntity> page = new Page<>(controlBoxForm.getPage(), controlBoxForm.getSize());
        // 查询条件
        LambdaQueryWrapper<ControlBoxEntity> where = new LambdaQueryWrapper<>();
        where.eq(StringUtils.isNotEmpty(controlBoxForm.getBrand()), ControlBoxEntity::getBrand, controlBoxForm.getBrand())
                .eq(StringUtils.isNotEmpty(controlBoxForm.getModel()), ControlBoxEntity::getModel, controlBoxForm.getModel())
                .like(StringUtils.isNotEmpty(controlBoxForm.getName()), ControlBoxEntity::getName, controlBoxForm.getName())
                .eq(Objects.nonNull(controlBoxForm.getDateManufacture()), ControlBoxEntity::getDateManufacture, controlBoxForm.getDateManufacture())
                .le(Objects.nonNull(controlBoxForm.getMaxTemperature()), ControlBoxEntity::getMaxTemperature, controlBoxForm.getMaxTemperature())
                .ge(Objects.nonNull(controlBoxForm.getMinTemperature()), ControlBoxEntity::getMinTemperature, controlBoxForm.getMinTemperature())
                .orderByDesc(ControlBoxEntity::getStatus)
                .orderByDesc(ControlBoxEntity::getUpdateTime)
                .orderByDesc(ControlBoxEntity::getCreateTime)
                .orderByAsc(ControlBoxEntity::getName);
        // 查询结果
        IPage<ControlBoxEntity> list = this.page(page, where);
        // ControlBoxEntity to ControlBoxVO
        List<ControlBoxVO> collect = list.getRecords().stream().map(ControlBoxVO::new).collect(Collectors.toList());

        IPage<ControlBoxVO> result = new Page<>(controlBoxForm.getPage(), controlBoxForm.getSize());
        BeanUtils.copyProperties(list, result);
        result.setRecords(collect);
        return result;
    }

    @Override
    public String add(ControlBoxAddForm controlBoxForm, Long userId) {
        if (!this.checkSn(controlBoxForm.getSn())) {
            return "SN码已经存在";
        }

        ControlBoxEntity controlBox = new ControlBoxEntity();
        BeanUtils.copyProperties(controlBoxForm, controlBox);
        String customize = controlBoxForm.getCustomize().isEmpty() ? null : JSONObject.toJSONString(controlBoxForm.getCustomize());
        controlBox.setCustomize(customize);
        controlBox.setCreateBy(userId);
        controlBox.setCreateTime(LocalDateTime.now());
        controlBox.setUpdateBy(userId);
        controlBox.setUpdateTime(LocalDateTime.now());

        return this.save(controlBox) ? "" : "数据存储失败";
    }

    @Override
    public String update(ControlBoxUpdateForm controlBoxForm, Long userId) {
        ControlBoxEntity controlBox = this.getOne(new LambdaQueryWrapper<ControlBoxEntity>().eq(ControlBoxEntity::getId, controlBoxForm.getId()));
        if (Objects.isNull(controlBox)) {
            return "数据不存在";
        }

        if (!controlBoxForm.getSn().equals(controlBox.getSn())) {
            return "SN码不能更新";
        }

        BeanUtils.copyProperties(controlBoxForm, controlBox);
        String customize = controlBoxForm.getCustomize().isEmpty() ? "" : JSONObject.toJSONString(controlBoxForm.getCustomize());
        controlBox.setCustomize(customize);
        controlBox.setUpdateBy(userId);
        controlBox.setUpdateTime(LocalDateTime.now());

        return this.updateById(controlBox) ? "" : "数据更新失败";
    }

    @Override
    public String updateStatus(Integer id, Integer status, Long userId) {
        ControlBoxEntity controlBox = this.getOne(new LambdaQueryWrapper<ControlBoxEntity>().eq(ControlBoxEntity::getId, id));
        if (Objects.isNull(controlBox)) {
            return "数据不存在";
        }

        if (controlBox.getStatus().equals(status)) {
            return "";
        }

        if (status != 1 && status != 0) {
            return "状态数据有误，仅支持启用与停用";
        }

        controlBox.setStatus(status);
        controlBox.setUpdateBy(userId);
        controlBox.setUpdateTime(LocalDateTime.now());

        return this.updateById(controlBox) ? "" : "状态数据更新失败";
    }

    @Override
    public Boolean checkSn(String sn) {
        LambdaQueryWrapper<ControlBoxEntity> where = new LambdaQueryWrapper<>();
        where.eq(ControlBoxEntity::getSn, sn);
        List<ControlBoxEntity> list = this.list(where);
        return list.isEmpty();
    }

    @Override
    public List<String> getAllBrands() {
        LambdaQueryWrapper<ControlBoxEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ControlBoxEntity::getBrand)
                .isNotNull(ControlBoxEntity::getBrand)
                .ne(ControlBoxEntity::getBrand, "")
                .groupBy(ControlBoxEntity::getBrand)
                .orderByAsc(ControlBoxEntity::getBrand);
        return listObjs(queryWrapper, o -> (String) o);
    }

    @Override
    public List<String> getAllModels() {
        LambdaQueryWrapper<ControlBoxEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ControlBoxEntity::getModel)
                .isNotNull(ControlBoxEntity::getModel)
                .ne(ControlBoxEntity::getModel, "")
                .groupBy(ControlBoxEntity::getModel)
                .orderByAsc(ControlBoxEntity::getModel);
        return listObjs(queryWrapper, o -> (String) o);
    }
}