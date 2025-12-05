package com.skydss.hardware.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.hardware.domain.entity.DockEntity;
import com.skydss.hardware.domain.entity.OtherEntity;
import com.skydss.hardware.domain.form.OtherAddForm;
import com.skydss.hardware.domain.form.OtherQueryForm;
import com.skydss.hardware.domain.form.OtherUpdateForm;
import com.skydss.hardware.domain.vo.OtherVO;
import com.skydss.hardware.mapper.OtherMapper;
import com.skydss.hardware.service.IOtherService;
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
public class OtherServiceImpl extends ServiceImpl<OtherMapper, OtherEntity> implements IOtherService {

    @Autowired
    private ITypeService typeService;

    @Override
    public IPage<OtherVO> list(OtherQueryForm otherForm) {
        // 分页数据
        IPage<OtherEntity> page = new Page<>(otherForm.getPage(), otherForm.getSize());
        // 查询条件
        LambdaQueryWrapper<OtherEntity> where = new LambdaQueryWrapper<>();
        where.eq(StringUtils.isNotEmpty(otherForm.getBrand()), OtherEntity::getBrand, otherForm.getBrand())
                .eq(StringUtils.isNotEmpty(otherForm.getModel()), OtherEntity::getModel, otherForm.getModel())
                .like(StringUtils.isNotEmpty(otherForm.getName()), OtherEntity::getName, otherForm.getName())
                .eq(Objects.nonNull(otherForm.getDateManufacture()), OtherEntity::getDateManufacture, otherForm.getDateManufacture())
                .in(!otherForm.getTypes().isEmpty(), OtherEntity::getType, otherForm.getTypes())
                .le(Objects.nonNull(otherForm.getMaxTemperature()), OtherEntity::getMaxTemperature, otherForm.getMaxTemperature())
                .ge(Objects.nonNull(otherForm.getMinTemperature()), OtherEntity::getMinTemperature, otherForm.getMinTemperature())
                .orderByDesc(OtherEntity::getStatus)
                .orderByDesc(OtherEntity::getUpdateTime)
                .orderByDesc(OtherEntity::getCreateTime)
                .orderByAsc(OtherEntity::getName);
        // 查询结果
        IPage<OtherEntity> list = this.page(page, where);
        // OtherEntity to OtherVO
        Map<Integer, String> typeNameMap = typeService.getTypeNameMap();
        List<OtherVO> collect = list.getRecords().stream().map(o->{
            String typeName = typeNameMap.getOrDefault(o.getType(), "");
            return new OtherVO(o,typeName);
        }).collect(Collectors.toList());

        IPage<OtherVO> result = new Page<>(otherForm.getPage(), otherForm.getSize());
        BeanUtils.copyProperties(list, result);
        result.setRecords(collect);
        return result;
    }

    @Override
    public String add(OtherAddForm otherForm, Long userId) {
        if (!this.checkSn(otherForm.getSn())) {
            return "SN码已经存在";
        }

        String typeName = typeService.getParentTypeName(otherForm.getType().longValue());
        if (!"其它设备".equals(typeName)) {
            return "设备类型错误";
        }

        OtherEntity other = new OtherEntity();
        BeanUtils.copyProperties(otherForm, other);
        String customize = otherForm.getCustomize().isEmpty() ? null : JSONObject.toJSONString(otherForm.getCustomize());
        other.setCustomize(customize);
        other.setCreateBy(userId);
        other.setCreateTime(LocalDateTime.now());
        other.setUpdateBy(userId);
        other.setUpdateTime(LocalDateTime.now());

        return this.save(other) ? "" : "数据存储失败";
    }

    @Override
    public String update(OtherUpdateForm otherForm, Long userId) {
        OtherEntity other = this.getOne(new LambdaQueryWrapper<OtherEntity>().eq(OtherEntity::getId, otherForm.getId()));
        if (Objects.isNull(other)) {
            return "数据不存在";
        }

        if (!otherForm.getSn().equals(other.getSn())) {
            return "SN码不能更新";
        }

        String typeName = typeService.getParentTypeName(otherForm.getType().longValue());
        if (!"其它设备".equals(typeName)) {
            return "设备类型错误";
        }

        BeanUtils.copyProperties(otherForm, other);
        String customize = otherForm.getCustomize().isEmpty() ? "" : JSONObject.toJSONString(otherForm.getCustomize());
        other.setCustomize(customize);
        other.setUpdateBy(userId);
        other.setUpdateTime(LocalDateTime.now());

        return this.updateById(other) ? "" : "数据更新失败";
    }

    @Override
    public String updateStatus(Integer id, Integer status, Long userId) {
        OtherEntity other = this.getOne(new LambdaQueryWrapper<OtherEntity>().eq(OtherEntity::getId, id));
        if (Objects.isNull(other)) {
            return "数据不存在";
        }

        if (other.getStatus().equals(status)) {
            return "";
        }

        if (status != 1 && status != 0) {
            return "状态数据有误，仅支持启用与停用";
        }

        other.setStatus(status);
        other.setUpdateBy(userId);
        other.setUpdateTime(LocalDateTime.now());

        return this.updateById(other) ? "" : "状态数据更新失败";
    }

    @Override
    public Boolean checkSn(String sn) {
        LambdaQueryWrapper<OtherEntity> where = new LambdaQueryWrapper<>();
        where.eq(OtherEntity::getSn, sn);
        List<OtherEntity> list = this.list(where);
        return list.isEmpty();
    }

    /**
     * 获取所有其他设备品牌（去重、非空）
     */
    @Override
    public List<String> getAllBrands() {
        LambdaQueryWrapper<OtherEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(OtherEntity::getBrand)
                .isNotNull(OtherEntity::getBrand)
                .ne(OtherEntity::getBrand, "")
                .groupBy(OtherEntity::getBrand)
                .orderByAsc(OtherEntity::getBrand);
        return listObjs(queryWrapper, o -> (String) o);
    }

    /**
     * 获取所有其他设备型号（去重、非空）
     */
    @Override
    public List<String> getAllModels() {
        LambdaQueryWrapper<OtherEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(OtherEntity::getModel)
                .isNotNull(OtherEntity::getModel)
                .ne(OtherEntity::getModel, "")
                .groupBy(OtherEntity::getModel)
                .orderByAsc(OtherEntity::getModel);
        return listObjs(queryWrapper, o -> (String) o);
    }
}