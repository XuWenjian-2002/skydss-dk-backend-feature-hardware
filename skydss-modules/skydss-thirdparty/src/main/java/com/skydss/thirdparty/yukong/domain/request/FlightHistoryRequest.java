package com.skydss.thirdparty.yukong.domain.request;

import lombok.Data;

/**
 * 飞行历史查询请求参数封装类
 * 用于封装调用飞行历史接口所需的查询条件
 */
@Data
public class FlightHistoryRequest {
    /**
     * 云盒编号（可选）
     * 若传入，则只查询该云盒的飞行记录；若为空，则查询用户所有云盒的飞行记录
     */
    private String boxSn;

    /**
     * 查询开始时间（格式：yyyy-MM-dd）
     * 用于限定飞行任务的起始日期范围
     */
    private String startTime;

    /**
     * 查询结束时间（格式：yyyy-MM-dd）
     * 用于限定飞行任务的结束日期范围
     */
    private String endTime;

    /**
     * 当前页码（可选，默认值为1）
     * 支持分页查询，表示当前请求的数据页数
     */
    private int pageIndex;

    /**
     * 每页显示数量（可选，默认值为15）
     * 控制每页返回的飞行记录条目数量
     */
    private int pageSize;
}
