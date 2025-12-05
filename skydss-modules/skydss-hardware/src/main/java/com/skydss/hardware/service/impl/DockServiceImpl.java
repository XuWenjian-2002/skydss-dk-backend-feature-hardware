package com.skydss.hardware.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.hardware.domain.entity.DockEntity;
import com.skydss.hardware.domain.entity.DroneEntity;
import com.skydss.hardware.domain.form.DockAddForm;
import com.skydss.hardware.domain.form.DockQueryForm;
import com.skydss.hardware.domain.form.DockUpdateForm;
import com.skydss.hardware.domain.vo.DockVO;
import com.skydss.hardware.mapper.DockMapper;
import com.skydss.hardware.service.IDockService;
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
public class DockServiceImpl extends ServiceImpl<DockMapper, DockEntity> implements IDockService {

    @Override
    public IPage<DockVO> list(DockQueryForm dockForm) {
        // 分页数据
        IPage<DockEntity> page = new Page<>(dockForm.getPage(), dockForm.getSize());
        // 查询条件
        LambdaQueryWrapper<DockEntity> where = new LambdaQueryWrapper<>();
        where.eq(StringUtils.isNotEmpty(dockForm.getBrand()), DockEntity::getBrand, dockForm.getBrand())
                .eq(StringUtils.isNotEmpty(dockForm.getModel()), DockEntity::getModel, dockForm.getModel())
                .like(StringUtils.isNotEmpty(dockForm.getName()), DockEntity::getName, dockForm.getName())
                .eq(Objects.nonNull(dockForm.getDateManufacture()), DockEntity::getDateManufacture, dockForm.getDateManufacture())
                .le(Objects.nonNull(dockForm.getMaxAltitude()), DockEntity::getMaxAltitude, dockForm.getMaxAltitude())
                .le(Objects.nonNull(dockForm.getMaxWindSpeed()), DockEntity::getMaxWindSpeed, dockForm.getMaxWindSpeed())
                .le(Objects.nonNull(dockForm.getMaxTemperature()), DockEntity::getMaxTemperature, dockForm.getMaxTemperature())
                .ge(Objects.nonNull(dockForm.getMinTemperature()), DockEntity::getMinTemperature, dockForm.getMinTemperature())
                .orderByDesc(DockEntity::getStatus)
                .orderByDesc(DockEntity::getUpdateTime)
                .orderByDesc(DockEntity::getCreateTime)
                .orderByAsc(DockEntity::getName);
        // 查询结果
        IPage<DockEntity> list = this.page(page, where);
        // DockEntity to DockVO
        List<DockVO> collect = list.getRecords().stream().map(DockVO::new).collect(Collectors.toList());

        IPage<DockVO> result = new Page<>(dockForm.getPage(), dockForm.getSize());
        BeanUtils.copyProperties(list, result);
        result.setRecords(collect);
        return result;
    }

    @Override
    public String add(DockAddForm dockForm, Long userId) {
        if (!this.checkSn(dockForm.getSn())) {
            return "SN码已经存在";
        }

        DockEntity dock = new DockEntity();
        BeanUtils.copyProperties(dockForm, dock);
        String customize = dockForm.getCustomize().isEmpty() ? null : JSONObject.toJSONString(dockForm.getCustomize());
        dock.setCustomize(customize);
        dock.setCreateBy(userId);
        dock.setCreateTime(LocalDateTime.now());
        dock.setUpdateBy(userId);
        dock.setUpdateTime(LocalDateTime.now());

        return this.save(dock) ? "" : "数据存储失败";
    }

    @Override
    public String update(DockUpdateForm dockForm, Long userId) {
        DockEntity dock = this.getOne(new LambdaQueryWrapper<DockEntity>().eq(DockEntity::getId, dockForm.getId()));
        if (Objects.isNull(dock)) {
            return "数据不存在";
        }

        if (!dockForm.getSn().equals(dock.getSn())) {
            return "SN码不能更新";
        }

        BeanUtils.copyProperties(dockForm, dock);
        String customize = dockForm.getCustomize().isEmpty() ? "" : JSONObject.toJSONString(dockForm.getCustomize());
        dock.setCustomize(customize);
        dock.setUpdateBy(userId);
        dock.setUpdateTime(LocalDateTime.now());

        return this.updateById(dock) ? "" : "数据更新失败";
    }

    @Override
    public String updateStatus(Integer id, Integer status, Long userId) {
        DockEntity dock = this.getOne(new LambdaQueryWrapper<DockEntity>().eq(DockEntity::getId, id));
        if (Objects.isNull(dock)) {
            return "数据不存在";
        }

        if (dock.getStatus().equals(status)) {
            return "";
        }

        if (status != 1 && status != 0) {
            return "状态数据有误，仅支持启用与停用";
        }

        dock.setStatus(status);
        dock.setUpdateBy(userId);
        dock.setUpdateTime(LocalDateTime.now());

        return this.updateById(dock) ? "" : "状态数据更新失败";
    }

    @Override
    public Boolean checkSn(String sn) {
        LambdaQueryWrapper<DockEntity> where = new LambdaQueryWrapper<>();
        where.eq(DockEntity::getSn, sn);
        List<DockEntity> list = this.list(where);
        return list.isEmpty();
    }

    /**
     * 获取所有机场设备品牌（去重、非空）
     */
    @Override
    public List<String> getAllBrands() {
        LambdaQueryWrapper<DockEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(DockEntity::getBrand)
                .isNotNull(DockEntity::getBrand)
                .ne(DockEntity::getBrand, "")
                .groupBy(DockEntity::getBrand)
                .orderByAsc(DockEntity::getBrand);
        return listObjs(queryWrapper, o -> (String) o);
    }

    /**
     * 获取所有机场设备型号（去重、非空）
     */
    @Override
    public List<String> getAllModels() {
        LambdaQueryWrapper<DockEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(DockEntity::getModel)
                .isNotNull(DockEntity::getModel)
                .ne(DockEntity::getModel, "")
                .groupBy(DockEntity::getModel)
                .orderByAsc(DockEntity::getModel);
        return listObjs(queryWrapper, o -> (String) o);
    }
}