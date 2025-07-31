package com.skydss.dataaccess.dji.wayline.model.param;

import com.dji.sdk.cloudapi.wayline.OutOfControlActionEnum;
import com.dji.sdk.cloudapi.wayline.TaskTypeEnum;
import com.dji.sdk.cloudapi.wayline.WaylineTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.util.List;

/**
 * 创建作业的参数类
 * 用于定义创建作业时所需的各种参数，包括作业的基本信息、飞行路径类型、任务类型以及返回家园的 altitude 等
 *
 * @author sean
 * @version 1.1
 * @date 2022/6/1
 */
@Data
public class CreateJobParam {

    /**
     * 作业名称
     * 用于标识作业的名称，是创建作业时必须提供的信息
     */
    @NotBlank
    private String name;

    /**
     * 文件 ID
     * 用于标识作业文件的唯一 ID，创建作业时必须提供
     */
    @NotBlank
    private String fileId;

    /**
     * 机场序列号
     * 用于标识机场的序列号，是创建作业时必须提供的参数
     */
    @NotBlank
    private String dockSn;

    /**
     * 飞行路径类型
     * 定义了作业的飞行路径类型，是创建作业时必须指定的参数
     */
    @NotNull
    private WaylineTypeEnum waylineType;

    /**
     * 任务类型
     * 定义了作业的任务类型，是创建作业时必须指定的参数
     */
    @NotNull
    private TaskTypeEnum taskType;

    /**
     * 返航高度
     * 设置无人机返航时的最小 altitude，有最小值和最大值限制
     */
    @Range(min = 20, max = 500)
    @NotNull
    private Integer rthAltitude;

    /**
     * 遥控器失控动作 {"0":"返航","1":"悬停","2":"降落"}
     * 定义了无人机在失控后将采取的动作，是创建作业时必须指定的参数
     */
    @NotNull
    private OutOfControlActionEnum outOfControlAction;

    /**
     * 最小电池容量
     * 设置无人机执行任务前要求的最小电池容量，有最小值和最大值限制
     */
    @Range(min = 50, max = 90)
    private Integer minBatteryCapacity;

    /**
     * 最小存储容量
     * 设置无人机执行任务前要求的最小存储容量，用于确保有足够的空间保存任务数据
     */
    private Integer minStorageCapacity;

    /**
     * 任务执行的天数
     * 用于定义任务将在哪些天执行，通过列表形式提供
     */
    private List<Long> taskDays;

    /**
     * 任务执行的时段
     * 用于定义任务将在哪些时段执行，每个时段由开始和结束时间组成
     */
    private List<List<Long>> taskPeriods;
}
