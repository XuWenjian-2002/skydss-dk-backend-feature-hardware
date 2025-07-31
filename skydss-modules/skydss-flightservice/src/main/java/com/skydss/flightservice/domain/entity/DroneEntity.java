package com.skydss.flightservice.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
@TableName("dss_drone")
public class DroneEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	/**
	* ID	唯一标识
	*/
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	* 品牌
	*/
	private String brand;

	/**
	* 型号
	*/
	private String model;

	/**
	* SN号
	*/
	private String sn;

	/**
	 * 名称
	 */
	private String name;

	/**
	* 出厂日期
	*/
	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate dateManufacture;

	/**
	 * 最大载重(斤)
	 */
	private Integer maxCapacityLoad;

	/**
	 * 最大抗风速(米/秒)
	 */
	private Integer maxWindSpeed;

	/**
	* 最高工作环境温度
	*/
	private Integer maxTemperature;

	/**
	* 最低工作环境温度
	*/
	private Integer minTemperature;

	/**
	 * 自定义字段(JSON)
	 */
	private String customize;

	/**
	 * 状态（1正常 0停用）
	 */
	private Integer status;

	/**
	 * 创建者
	 */
	@TableField(value = "create_by", fill = FieldFill.INSERT)
	private Long createBy;

	/**
	 * 创建时间
	 */
	@TableField(value = "create_time", fill = FieldFill.INSERT)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	 * 更新者
	 */
	@TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
	private Long updateBy;

	/**
	 * 更新时间
	 */
	@TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;
}