package com.skydss.flightservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 航线表
 *
 * @author yjh 
 * @since 2025-06-24
 */

@Data
@TableName("dss_airline")
public class AirlineEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	* 主键
	*/
	@TableId(type = IdType.AUTO)
	private Integer id;

	/**
	* 名称
	*/
	@TableField("name")
	private String name;

	/**
	* 绝对高度（ASL）：航点高度相对于海拔面/椭球面高度保持不变。相对起飞点高度（ALT）：航点高度相对起飞点高度保持不变。相对地面高度（AGL）：航点高度相对地面高度保持不变。
	*/
	@TableField("height_mode")
	private Object heightMode;

	/**
	* 航线元数据
	*/
	@TableField("metadata")
	private String metadata;

	/**
	 * 高度 单位：m
	 */
	@TableField("height")
	private Integer height;

	/**
	 * 航线距离 单位：m
	 */
	@TableField("distance")
	private Double distance;

	/**
	* 状态（1正常 0停用）
	*/
	@TableField("status")
	private Integer status;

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
	* 修改时间
	*/
	@TableField("update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

}