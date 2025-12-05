package com.skydss.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 设备制造商
 *
 * @author yjh 
 * @since 2024-08-12
 */

@Data
@TableName("device_maker")
public class DeviceMaker extends BaseEntity {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	private String id;

	/**
	* 编号
	*/
	@TableField("code")
	private String code;

	/**
	* 名称
	*/
	@NotEmpty(message = "名称不能为空")
	@TableField("name")
	private String name;

	/**
	* 统一社会信用代码
	*/
	@NotEmpty(message = "统一社会信用代码不能为空")
	@TableField("social_creditcode")
	private String socialCreditcode;

	/**
	* 类型 生产厂家类型： 0>无人机厂家 1>挂载厂家
	*/
	@TableField("type_code")
	private String typeCode;

	/**
	* 所在国家 生产厂家所在的国家名称。
	*/
	@NotEmpty(message = "统一社会信用代码不能为空")
	@TableField("country")
	private String country;

	/**
	* 省份 生产厂家所在的省份或州。
	*/
	@NotEmpty(message = "统一社会信用代码不能为空")
	@TableField("province")
	private String province;

	/**
	* 城市 生产厂家所在的城市。
	*/
	@NotEmpty(message = "统一社会信用代码不能为空")
	@TableField("city")
	private String city;

	/**
	* 详细地址 生产厂家的详细地址信息。
	*/
	@NotEmpty(message = "统一社会信用代码不能为空")
	@TableField("address")
	private String address;

	/**
	* 官方网站 生产厂家的官方网站链接。
	*/
	@TableField("website")
	private String website;

	/**
	* 联系人 厂家的主要联系人姓名
	*/
	@NotEmpty(message = "统一社会信用代码不能为空")
	@TableField("contact_person")
	private String contactPerson;

	/**
	* 联系电话 厂家的联系电话。
	*/
	@NotEmpty(message = "统一社会信用代码不能为空")
	@TableField("phone")
	private String phone;

	/**
	* 电子邮件 厂家的官方电子邮箱地址。
	*/
	@TableField("email")
	private String email;

	/**
	* 传真
	*/
	@TableField("fax")
	private String fax;

	/**
	* 描述 关于生产厂家的简短描述或业务范围。
	*/
	@TableField("description")
	private String description;

	/**
	* 主要产品 列出该厂家生产的主打无人机型号或产品系列。
	*/
	@TableField("main_products")
	private String mainProducts;

	/**
	* 经度 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
	*/
	@NotNull(message = "统一社会信用代码不能为空")
	@TableField("longitude")
	private BigDecimal longitude;

	/**
	* 纬度 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
	*/
	@NotNull(message = "统一社会信用代码不能为空")
	@TableField("latitude")
	private BigDecimal latitude;

}