package com.skydss.module.skydssactiviti.flightmanage.query;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.module.skydssactiviti.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
* 飞行计划申请表查询
*
* @author YLP yanliping@skydss.com
* @since 2024-09-20
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行计划申请表查询")
public class FlightPlanApplyQuery extends BaseQuery {

    /**
     * 查询条件
     */
    @Schema(description = "查询条件")
    private String searchValue;


    /**
     * 任务名称
     */
    @Schema(description = "任务名称")
    private String name;

    /**
     * 当前节点
     */
    @Schema(description = "当前节点")
    private String taskName;


    /**
     * 业务模块
     */
    @Schema(description = "业务模块")
    private String approvalName;

    /**
     * 申请人
     */
    @Schema(description = "申请人")
    private String applicantName;


    /**
     * nickName
     */
    @Schema(description = "nickName")
    private String nickName;

    /**
     * 创建者
     */
    @Schema(description = "创建者")
    private Long createBy;

//    /**
//     * 开始时间
//     */
//    @Schema(description = "开始时间")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date startTime;
//
//    /**
//     * 结束时间
//     */
//    @Schema(description = "结束时间")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date endTime;


    private String  verificationCode;



}