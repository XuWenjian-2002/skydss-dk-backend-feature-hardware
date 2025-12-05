package com.skydss.flightservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.flightservice.domain.entity.InspectionEntity;
import com.skydss.flightservice.domain.enums.TaskExecutionStatuEnum;
import com.skydss.flightservice.domain.form.InspectionAddForm;
import com.skydss.flightservice.domain.form.InspectionQueryForm;
import com.skydss.flightservice.domain.form.InspectionForm;
import com.skydss.flightservice.domain.form.InspectionTasksQueryForm;
import com.skydss.flightservice.domain.vo.TaskExecutionPlanVO;
import com.skydss.flightservice.domain.vo.InspectionVO;
import com.skydss.flightservice.mapper.InspectionMapper;
import com.skydss.flightservice.mapper.TaskExecutionPlanMapper;
import com.skydss.flightservice.service.IInspectionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author yjh
 * @since 2025-06-30
 */
@Service
public class InspectionServiceImpl extends ServiceImpl<InspectionMapper, InspectionEntity> implements IInspectionService {

    @Autowired
    private TaskExecutionPlanMapper taskExecutionPlanMapper;

    @Override
    public InspectionVO getInfoById(Integer id) {
        InspectionEntity entity = this.getById(id);
        if (entity != null) {
            return new InspectionVO(entity);
        }
        return null;
    }

    @Override
    public IPage<InspectionVO> list(InspectionQueryForm inspectionQueryForm) {
        LambdaQueryWrapper<InspectionEntity> where = new LambdaQueryWrapper<>();
        where.likeRight(StringUtils.isNotEmpty(inspectionQueryForm.getName()), InspectionEntity::getName, inspectionQueryForm.getName());
        // 只有当 status 不为 null 时才添加查询条件
        if (inspectionQueryForm.getStatus() != null) {
            where.eq(InspectionEntity::getStatus, inspectionQueryForm.getStatus());
        }
        where.orderByDesc(InspectionEntity::getStatus).orderByAsc(InspectionEntity::getId);

        IPage<InspectionEntity> page = this.page(new Page<>(inspectionQueryForm.getPage(), inspectionQueryForm.getSize()), where);
        List<InspectionVO> collect = page.getRecords().stream().map(InspectionVO::new).collect(Collectors.toList());

        IPage<InspectionVO> result = new Page<>(inspectionQueryForm.getPage(), inspectionQueryForm.getSize());
        BeanUtils.copyProperties(page, result);
        result.setRecords(collect);
        return result;
    }

    @Override
    public List<InspectionVO> listAll() {
        // 获取所有
        LambdaQueryWrapper<InspectionEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(InspectionEntity::getStatus, "1");
        queryWrapper.orderByDesc(InspectionEntity::getCreateTime);
        List<InspectionEntity> inspectionEntities = this.list(queryWrapper);
        List<InspectionVO> inspectionVOS = inspectionEntities.stream().map(InspectionVO::new).collect(Collectors.toList());
        return inspectionVOS;
    }

    @Override
    public String add(InspectionAddForm inspectionAddForm, Long userId) {

        if (!this.checkName(inspectionAddForm.getName())) {
            return "当前巡检模板名称已经存在";
        }
        if (!this.checkCode(inspectionAddForm.getCode())) {
            return "当前巡检模板编号已经存在";
        }

        InspectionEntity entity = new InspectionEntity();
        entity.setName(inspectionAddForm.getName());
        entity.setCode(inspectionAddForm.getCode());
        entity.setObjective(inspectionAddForm.getObjective());
        entity.setStatus(1);
        entity.setCreateBy(userId);
        entity.setCreateTime(LocalDateTime.now());

        return this.save(entity) ? "" : "数据存储失败";
    }

    @Override
    public String update(InspectionForm inspectionTempUpdateForm, Long userId) {

        InspectionEntity entity = this.getOne(new LambdaQueryWrapper<InspectionEntity>().eq(InspectionEntity::getId, inspectionTempUpdateForm.getId()));

        if (Objects.isNull(entity)) {
            return "数据不存在";
        }

        entity.setName(inspectionTempUpdateForm.getName());
        entity.setCode(inspectionTempUpdateForm.getCode());
        entity.setObjective(inspectionTempUpdateForm.getObjective());
        entity.setUpdateBy(userId);
        entity.setUpdateTime(LocalDateTime.now());
        return this.updateById(entity) ? "" : "数据更新失败";
    }

    @Override
    public String updateStatus(Long id, Integer status, Long userId) {
        InspectionEntity entity = this.getOne(new LambdaQueryWrapper<InspectionEntity>().eq(InspectionEntity::getId, id));
        if (Objects.isNull(entity)) {
            return "数据不存在";
        }
        if (entity.getStatus().equals(status)) {
            return "";
        }
        if (status != 1 && status != 0) {
            return "状态数据有误，仅支持启用与停用";
        }
        entity.setStatus(status);
        entity.setUpdateBy(userId);
        entity.setUpdateTime(LocalDateTime.now());

        return this.updateById(entity) ? "" : "状态数据更新失败";
    }

    private boolean checkCode(String code) {
        LambdaQueryWrapper<InspectionEntity> where = new LambdaQueryWrapper<>();
        where.eq(InspectionEntity::getCode, code);
        List<InspectionEntity> list = this.list(where);
        return list.isEmpty();
    }

    private boolean checkName(String name) {
        LambdaQueryWrapper<InspectionEntity> where = new LambdaQueryWrapper<>();
        where.eq(InspectionEntity::getName, name);
        List<InspectionEntity> list = this.list(where);
        return list.isEmpty();
    }

}