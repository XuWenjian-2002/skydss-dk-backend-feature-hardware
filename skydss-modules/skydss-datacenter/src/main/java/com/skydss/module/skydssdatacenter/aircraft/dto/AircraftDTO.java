package com.skydss.module.skydssdatacenter.aircraft.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.aircraft.entity.AircraftModel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 航空器
 *
 * @author ylp
 * @since 2024-08-12
 */
@Data
public class AircraftDTO  implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 实名登记标志
	 */
	@TableField("realname_registration_mark")
	private String 	realnameRegistrationMark;

	/**
	 * 产品序列号(MSN) 由各无人机生产商自行定义无人机系统的出厂编号，由多位字符组成，产品序列号要求与实名认证系统注册的一致;
	 */
	@NotEmpty(message = "产品序列号(MSN)不能为空")
	@TableField("msn")
	private String msn;

	/**
	 * 持有人
	 */
	@TableField("owner")
	private String owner;

	@TableField(exist = false)
	private String modelName;

	/**
	 * 设备运行类型 设备运行类型，微型/轻型(I或 II)/小型(III)/中型(IV)/大型(X)
	 */
	@TableField("run_type_code")
	private String runTypeCode;

	/**
	 * 设备类型 设备类型，多旋翼/固定翼/直升机/垂直起降固定翼/自转旋翼/飞艇/其它
	 */
	@NotEmpty(message = "设备类型不能为空")
	@TableField("type_code")
	private String typeCode;

	@Excel(name = "设备制造商")
	private String deviceMakerName;

	/**
	 * 巡航速度 单位:米每秒(m/s)
	 */
	@NotNull(message = "巡航速度不能为空")
	@TableField("cruising_speed")
	private Integer cruisingSpeed;

	/**
	 * 最大飞行高度 单位:米(m)
	 */
	@TableField("max_flight_height")
	private BigDecimal maxFlightHeight;

	/**
	 * 最大续航里程 单位:千米(km)
	 */
	@NotNull(message = "最大航程不能为空")
	@TableField("max_range")
	private BigDecimal maxRange;

	/**
	 * 空机重量 单位：千克（kg）无人机机体、电池、燃料容器等固态装置重量总和，
	 */
	@NotNull(message = "空机重量不能为空")
	@TableField("empty_weight")
	private BigDecimal emptyWeight;

	/**
	 * 最大荷载 单位：千克（kg）
	 */
	@NotNull(message = "最大荷载不能为空")
	@TableField("payload")
	private BigDecimal payload;

	@TableField(exist = false)
	private AircraftModel aircraftModel;

}