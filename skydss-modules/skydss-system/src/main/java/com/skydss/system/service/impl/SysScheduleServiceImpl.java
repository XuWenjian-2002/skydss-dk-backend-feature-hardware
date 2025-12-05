package com.skydss.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import com.skydss.system.domain.SysSchedule;
import com.skydss.system.mapper.SysScheduleMapper;
import com.skydss.system.query.SysScheduleQuery;
import com.skydss.system.service.ISysScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 日程表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-24
 */
@Service
public class SysScheduleServiceImpl extends ServiceImpl<SysScheduleMapper, SysSchedule> implements ISysScheduleService {

    @Autowired
    private SysScheduleMapper sysScheduleMapper;

    @Override
    public IPage<SysSchedule> getSysSchedulesPage(SysScheduleQuery query) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        IPage<SysSchedule> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<SysSchedule> queryWrapper = new MPJLambdaWrapper<SysSchedule>()
                .eq(SysSchedule::getCreateBy, sysUser.getUserId());
        IPage<SysSchedule> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public List<Map<String, Object>>  getSysSchedulesList() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        MPJLambdaWrapper<SysSchedule> queryWrapper = new MPJLambdaWrapper<SysSchedule>()
                .eq(SysSchedule::getCreateBy, sysUser.getUserId());
        List<SysSchedule> list = sysScheduleMapper.selectList(queryWrapper);
        List<Map<String, Object>> filteredContents = ContentFilter.filterContents(list);
        return filteredContents;
    }

    @Override
    public List<SysSchedule> getSysSchedulesListByDate(Date startDate) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        int deleted = 0;
        List<SysSchedule> list = sysScheduleMapper.getSysSchedulesList(startDate, sysUser.getUserId(),deleted);
        return list;
    }

    @Override
    public SysSchedule getInfoById(String id) {
        SysSchedule sysSchedule = sysScheduleMapper.selectById(id);
        return sysSchedule;
    }

    @Override
    public int saveSysSchedule(SysSchedule sysSchedule) {
        int rows = sysScheduleMapper.insert(sysSchedule);
        return rows;
    }

    @Override
    public int updateSysSchedule(SysSchedule sysSchedule) {
        UpdateWrapper<SysSchedule> updateWrapper = new UpdateWrapper<>();
        int rows = sysScheduleMapper.updateById(sysSchedule);
        return rows;
    }



    public class ContentFilter {
        public static List<Map<String, Object>>filterContents(List<SysSchedule> sourceList) {
            Map<String, List<String>> resultMap = new HashMap<>();
            for (SysSchedule entity : sourceList) {
                Date date = entity.getStartTime();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String formattedDate = sdf.format(date);
                resultMap.putIfAbsent(formattedDate, new ArrayList<>());
                resultMap.get(formattedDate).add(entity.getTitle());
            }

            List<Map<String, Object>> formattedList = new ArrayList<>();
            for (Map.Entry<String, List<String>> entry : resultMap.entrySet()) {
                Map<String, Object> formattedMap = new HashMap<>();
                formattedMap.put("date", entry.getKey().toString());
                formattedMap.put("title", entry.getValue());
                formattedList.add(formattedMap);
            }
            return formattedList;
        }
    }

}