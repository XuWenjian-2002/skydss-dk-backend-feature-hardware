package com.skydss.hardware.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.hardware.domain.entity.ParentTypeEntity;
import com.skydss.hardware.domain.entity.TypeEntity;
import com.skydss.hardware.domain.form.TypeAddForm;
import com.skydss.hardware.domain.form.TypeQueryForm;
import com.skydss.hardware.domain.form.TypeUpdateForm;
import com.skydss.hardware.domain.vo.TypeVO;
import com.skydss.hardware.mapper.ParentTypeMapper;
import com.skydss.hardware.mapper.TypeMapper;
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
public class TypeServiceImpl extends ServiceImpl<TypeMapper, TypeEntity> implements ITypeService {

    @Autowired
    private ParentTypeMapper parentTypeMapper;

    @Override
    public List<String> parentList() {
        List<ParentTypeEntity> list = parentTypeMapper.selectList(null);
        return list.stream().map(ParentTypeEntity::getTypeName).collect(Collectors.toList());
    }

    @Override
    public IPage<TypeVO> list(TypeQueryForm typeForm) {
        // 分页数据
        IPage<TypeEntity> page = new Page<>(typeForm.getPage(), typeForm.getSize());
        // 查询条件
        LambdaQueryWrapper<TypeEntity> where = new LambdaQueryWrapper<>();
        where.likeRight(StringUtils.isNotEmpty(typeForm.getParentTypeName()), TypeEntity::getParentTypeName, typeForm.getParentTypeName())
                .eq(StringUtils.isNotEmpty(typeForm.getStatus()), TypeEntity::getStatus, typeForm.getStatus())
                .orderByDesc(TypeEntity::getStatus)
                .orderByDesc(TypeEntity::getUpdateTime)
                .orderByDesc(TypeEntity::getCreateTime)
                .orderByAsc(TypeEntity::getTypeName);
        // 查询结果
        IPage<TypeEntity> list = this.page(page, where);
        // TypeEntity to TypeVO
        List<TypeVO> collect = list.getRecords().stream().map(TypeVO::new).collect(Collectors.toList());

        IPage<TypeVO> result = new Page<>(typeForm.getPage(), typeForm.getSize());
        BeanUtils.copyProperties(list, result);
        result.setRecords(collect);
        return result;
    }

    @Override
    public String add(TypeAddForm typeForm, Long userId) {
        ParentTypeEntity parentType = parentTypeMapper.selectOne(new LambdaQueryWrapper<ParentTypeEntity>().eq(ParentTypeEntity::getTypeName, typeForm.getParentTypeName()));
        if (Objects.isNull(parentType)) {
            return "父类型不能新增";
        }

        if (Objects.nonNull(this.getTypeOne(typeForm.getTypeName()))) {
            return "类型名称已经存在";
        }

        TypeEntity type = new TypeEntity();
        BeanUtils.copyProperties(typeForm, type);
        type.setCreateBy(userId);
        type.setCreateTime(LocalDateTime.now());
        type.setUpdateBy(userId);
        type.setUpdateTime(LocalDateTime.now());

        return this.save(type) ? "" : "数据存储失败";
    }

    @Override
    public String update(TypeUpdateForm typeForm, Long userId) {
        TypeEntity type = this.getOne(new LambdaQueryWrapper<TypeEntity>().eq(TypeEntity::getId, typeForm.getId()));
        if (Objects.isNull(type)) {
            return "数据不存在";
        }

        ParentTypeEntity parentType = parentTypeMapper.selectOne(new LambdaQueryWrapper<ParentTypeEntity>().eq(ParentTypeEntity::getTypeName, typeForm.getParentTypeName()));
        if (Objects.isNull(parentType)) {
            return "父类型不存在";
        }

        TypeEntity one = this.getTypeOne(typeForm.getTypeName());
        if (Objects.nonNull(one) && !Objects.equals(one.getId(), typeForm.getId())) {
            return "类型名称已经存在";
        }

        BeanUtils.copyProperties(typeForm, type);
        type.setUpdateBy(userId);
        type.setUpdateTime(LocalDateTime.now());

        return this.updateById(type) ? "" : "数据更新失败";
    }

    @Override
    public String updateStatus(Integer id, Integer status, Long userId) {
        TypeEntity type = this.getOne(new LambdaQueryWrapper<TypeEntity>().eq(TypeEntity::getId, id));
        if (Objects.isNull(type)) {
            return "数据不存在";
        }

        if (type.getStatus().equals(status)) {
            return "";
        }

        if (status != 1 && status != 0) {
            return "状态数据有误，仅支持启用与停用";
        }

        type.setStatus(status);
        type.setUpdateBy(userId);
        type.setUpdateTime(LocalDateTime.now());

        return this.updateById(type) ? "" : "状态数据更新失败";
    }

    @Override
    public String getParentTypeName(Long typeId) {
        TypeEntity type = this.getById(typeId);
        return Objects.isNull(type) ? "" : type.getParentTypeName();
    }

    @Override
    public Map<Integer, String> getTypeNameMap() {
        return this.list().stream().collect(Collectors.toMap(TypeEntity::getId, TypeEntity::getTypeName));
    }

    private TypeEntity getTypeOne(String typeName) {
        LambdaQueryWrapper<TypeEntity> where = new LambdaQueryWrapper<>();
        where.eq(TypeEntity::getTypeName, typeName);
        return this.getOne(where);
    }
}