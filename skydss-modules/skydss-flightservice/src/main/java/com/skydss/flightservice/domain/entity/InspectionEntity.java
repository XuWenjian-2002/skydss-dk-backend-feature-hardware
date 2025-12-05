package com.skydss.flightservice.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 巡检模版表
 *
 * @author yjh 
 * @since 2025-06-30
 */

@Data
@TableName("dss_inspection")
public class InspectionEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(type = IdType.AUTO)
	private Integer id;

	/**
	* 巡检模版名称
	*/
	@TableField("name")
	private String name;

	/**
	* 巡检模版编号
	*/
	@TableField("code")
	private String code;

	/**
	* 巡检模版目的
	*/
	@TableField("objective")
	private String objective;

	/**
	 * 状态（1正常 0停用）
	 */
	@TableField("status")
	private Integer status;

	/**
	 * 模版数据(JSON)
	 */
	@TableField("temp_data")
	private String tempData;

	/**
	* 创建者
	*/
	@TableField("create_by")
	private Long createBy;

	/**
	* 创建时间
	*/
	@TableField("create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	* 更新者
	*/
	@TableField("update_by")
	private Long updateBy;

	/**
	* 更新时间
	*/
	@TableField("update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

}