package com.skydss.dataaccess.dji.manage.model.param;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 设备HMS查询参数类
 * 用于封装查询设备HMS信息所需的参数
 * @author sean
 * @version 1.1
 * @date 2022/7/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeviceHmsQueryParam {

    /**
     * 设备序列号集合
     * 用于指定查询的设备范围
     */
    @JsonProperty("device_sn")
    private Set<String> deviceSn;

    /**
     * 查询开始时间
     * 用于限定查询的时间范围起点
     */
    @JsonProperty("begin_time")
    private Long beginTime;

    /**
     * 查询结束时间
     * 用于限定查询的时间范围终点
     */
    @JsonProperty("end_time")
    private Long endTime;

    /**
     * 语言设置
     * 用于指定返回信息的语言
     */
    private String language;

    /**
     * 消息内容
     * 用于查询特定消息信息
     */
    private String message;

    /**
     * 页码
     * 用于分页查询，指定当前页数
     */
    private Long page;

    /**
     * 每页大小
     * 用于分页查询，指定每页记录数
     */
    @JsonProperty("page_size")
    private Long pageSize;

    /**
     * 日志级别
     * 用于指定查询的日志级别
     */
    private Integer level;

    /**
     * 更新时间
     * 用于指定查询的更新时间点
     */
    @JsonProperty("update_time")
    private Long updateTime;
}
