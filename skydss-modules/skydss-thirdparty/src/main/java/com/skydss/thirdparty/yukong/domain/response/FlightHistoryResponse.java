package com.skydss.thirdparty.yukong.domain.response;

import com.skydss.thirdparty.yukong.domain.dto.FlightRecordDto;
import lombok.Data;

import java.util.List;

/**
 * 飞行历史接口响应数据封装类
 * 用于封装从飞行历史接口返回的整体响应数据结构
 */
@Data
public class FlightHistoryResponse {
    /**
     * 响应状态码
     * 表示本次请求的执行结果状态，0通常表示成功，非0表示异常或错误
     */
    private int state;

    /**
     * 总记录数
     * 表示当前查询条件下匹配的飞行记录总数（用于分页计算）
     */
    private int totalNum;

    /**
     * 飞行记录数据列表
     * 包含符合查询条件的飞行任务记录集合，每个元素是一个飞行任务的详细信息（FlightRecordDto）
     */
    private List<FlightRecordDto> content;
}
