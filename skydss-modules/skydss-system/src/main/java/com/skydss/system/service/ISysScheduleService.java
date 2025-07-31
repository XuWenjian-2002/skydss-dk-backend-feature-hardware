package com.skydss.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.system.domain.SysSchedule;
import com.skydss.system.query.SysScheduleQuery;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 日程表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-24
 */
public interface ISysScheduleService extends IService<SysSchedule> {

    IPage<SysSchedule> getSysSchedulesPage(SysScheduleQuery query);

    List<Map<String, Object>> getSysSchedulesList();

    List<SysSchedule> getSysSchedulesListByDate(Date startDate);

    SysSchedule getInfoById(String id);

    int saveSysSchedule(SysSchedule sysSchedule);

    int updateSysSchedule(SysSchedule sysSchedule);
}