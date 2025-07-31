package com.skydss.module.skydssdatacenter.aircraft.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 设备制造商
 *
 * @author yjh 
 * @since 2024-08-12
 */

@Data
@TableName("device_maker")
public class DeviceMaker extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@Excel(name = "主键")
	private String id;

	/**
	* 编号
	*/
	@TableField("code")
	@Excel(name = "编号")
	private String code;

	/**
	* 名称
	*/
	@TableField("name")
	@Excel(name = "名称")
	private String name;

	/**
	* 统一社会信用代码
	*/
	@TableField("social_creditcode")
	@Excel(name = "统一社会信用代码")
	private String socialCreditcode;

	/**
	* 类型 生产厂家类型： 0>无人机厂家 1>挂载厂家
	*/
	@TableField("type_code")
	@Excel(name = "生产厂家类型")
	private String typeCode;

	/**
	* 所在国家 生产厂家所在的国家名称。
	*/
	@TableField("country")
	@Excel(name = "所在国家")
	private String country;

	/**
	* 省份 生产厂家所在的省份或州。
	*/
	@TableField("province")
	@Excel(name = "省份")
	private String province;

	/**
	* 城市 生产厂家所在的城市。
	*/
	@TableField("city")
	@Excel(name = "城市")
	private String city;

	/**
	* 详细地址 生产厂家的详细地址信息。
	*/
	@TableField("address")
	@Excel(name = "详细地址")
	private String address;

	/**
	* 官方网站 生产厂家的官方网站链接。
	*/
	@TableField("website")
	@Excel(name = "官方网站")
	private String website;

	/**
	* 联系人 厂家的主要联系人姓名
	*/
	@TableField("contact_person")
	@Excel(name = "联系人")
	private String contactPerson;

	/**
	* 联系电话 厂家的联系电话。
	*/
	@TableField("phone")
	@Excel(name = "联系电话")
	private String phone;

	/**
	* 电子邮件 厂家的官方电子邮箱地址。
	*/
	@TableField("email")
	@Excel(name = "电子邮件")
	private String email;

	/**
	* 传真
	*/
	@TableField("fax")
	@Excel(name = "传真")
	private String fax;

	/**
	* 描述 关于生产厂家的简短描述或业务范围。
	*/
	@TableField("description")
	@Excel(name = "描述")
	private String description;

	/**
	* 主要产品 列出该厂家生产的主打无人机型号或产品系列。
	*/
	@TableField("main_products")
	@Excel(name = "主要产品")
	private String mainProducts;

	/**
	* 经度 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
	*/
	@TableField("longitude")
	@Excel(name = "经度")
	private BigDecimal longitude;

	/**
	* 纬度 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
	*/
	@TableField("latitude")
	@Excel(name = "纬度")
	private BigDecimal latitude;

}