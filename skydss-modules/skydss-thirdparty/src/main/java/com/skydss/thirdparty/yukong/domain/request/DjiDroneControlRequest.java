package com.skydss.thirdparty.yukong.domain.request;

import com.skydss.thirdparty.yukong.domain.dto.DjiDroneControlParamsDto;
import lombok.Data;

/**
 * DJI无人机控制请求类
 * 用于封装无人机控制的请求信息，包括命令类型、机库ID和控制参数
 */
@Data
public class DjiDroneControlRequest {
    /**
     * 指令编号，默认值为10016
     */
    private int command = 10016; // 默认值

    /**
     * 机场编号
     * 用于标识无人机所属的机库，是请求中的重要参数
     */
    private String hangarId;

    /**
     * 指令执行需要的参数
     * 包含具体的无人机控制参数，通过DjiDroneControlParamsDto类进行封装
     */
    private DjiDroneControlParamsDto params;
}
