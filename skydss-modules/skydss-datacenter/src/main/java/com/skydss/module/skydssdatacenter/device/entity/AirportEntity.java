package com.skydss.module.skydssdatacenter.device.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 起降场
 *
 * @author YLP
 * @since 1.0.0 2024-08-29
 */

@Data
@TableName("airport")
public class AirportEntity extends BaseEntity implements Serializable {
	/**
	* 主键
	*/
	@TableId
	@Excel(name = "主键")
	private String id;

	/**
	* 起降场编号
	*/
	@Excel(name = "起降场编号")
	private String code;

	/**
	* 起降场名称
	*/
	@Excel(name = "起降场名称")
	private String name;

	/**
	* 起降场分类
	*/
	@Excel(name = "起降场分类")
	private String typeCode;

	/**
	* SN码
	*/
	@Excel(name = "SN码")
	private String sn;

	/**
	* 生产厂家
	*/
	@Excel(name = "生产厂家")
	private String deviceMakerId;

	/**
	* 经度 起降场中心点，使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
	*/
	@Excel(name = "经度")
	private Long longitude;

	/**
	* 纬度 起降场中心点，使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
	*/
	@Excel(name = "纬度")
	private Long latitude;

	/**
	* 海拔高度 起降场中心点，单位：m，精确到小数点后2位
	*/
	@Excel(name = "海拔高度")
	private Long altitude;

	/**
	* 详细地址
	*/
	@Excel(name = "详细地址")
	private String address;

	/**
	* 面积 单位：平方米（m²）
	*/
	@Excel(name = "面积")
	private Long acreage;

	/**
	* 容量 架
	*/
	@Excel(name = "容量")
	private Long capacity;

	/**
	* 所有人
	*/
	@Excel(name = "所有人")
	private Long airportOwner;

	/**
	* 联系电话
	*/
	@Excel(name = "联系电话")
	private String phone;

	/**
	* 场内配置
	*/
	@Excel(name = "场内配置")
	private String configuration;

	/**
	* 有无跑道
	*/
	@Excel(name = "有无跑道")
	private Integer isRunway;

	/**
	* 跑道长度（如适用） 单位：m，取整数
	*/
	@Excel(name = "跑道长度")
	private Integer rwy;

	/**
	* 跑道方向（如适用） 单位：m，取整数
	*/
	@Excel(name = "跑道方向")
	private Integer airportAngle;

	/**
	* 跑道宽度（如适用） 起降场跑道方向宽度，单位：m，精确到整体数位置，无方向要求输入NAN
	*/
	@Excel(name = "跑道宽度")
	private Integer airportWidth;

	/**
	* 图片 存放路径
	*/
	@Excel(name = "图片")
	private String picture;

	/**
	* 启用状态 0代表未启用，1代表启用
	*/
	@Excel(name = "启用状态")
	private Integer isEnable;

}