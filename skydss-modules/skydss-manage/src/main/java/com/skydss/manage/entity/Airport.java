package com.skydss.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.manage.common.BaseEntity;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 起降场
 *
 * @author yjh 
 * @since 2024-08-21
 */
@EqualsAndHashCode(callSuper=false)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("airport")
public class Airport extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	private String id;

	/**
	* 起降场编号
	*/
	@TableField("code")
	private String code;

	/**
	* 起降场名称
	*/
	@NotEmpty(message = "名称不能为空")
	@TableField("name")
	private String name;

	/**
	* 起降场分类
	*/
	@TableField("type_code")
	private String typeCode;

	/**
	* SN码
	*/
	@TableField("sn")
	private String sn;

	/**
	* 厂商
	*/
//	@NotEmpty(message = "厂商不能为空")
	@TableField("device_maker_id")
	private String deviceMakerId;

	/**
	* 经度 起降场中心点，使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
	*/
//	@NotNull(message = "经度不能为空")
	@TableField("longitude")
	private BigDecimal longitude;

	/**
	* 纬度 起降场中心点，使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
	*/
//	@NotNull(message = "纬度不能为空")
	@TableField("latitude")
	private BigDecimal latitude;

	/**
	* 海拔高度 起降场中心点，单位：m，精确到小数点后2位
	*/
//	@NotNull(message = "海拔高度不能为空")
	@DecimalMax(value = "99999.99", message = "海拔高度不能超过99999.99米")
	@TableField("altitude")
	private BigDecimal altitude;

	/**
	* 详细地址
	*/
	@TableField("address")
	private String address;

	/**
	* 面积 单位：平方米（m²）
	*/
	@TableField("acreage")
	private BigDecimal acreage;

	/**
	* 容量 架
	*/
//	@NotNull(message = "容量不能为空")
	@Max(value = 2, message = "容量不能超过2")
	@TableField("capacity")
	private Integer capacity;

	/**
	* 所有人
	*/
	@TableField("airport_owner")
	private String airportOwner;

	/**
	* 联系电话
	*/
	@TableField("phone")
	private String phone;

	/**
	* 场内配置
	*/
	@TableField("configuration")
	private String configuration;

	/**
	* 有无跑道
	*/
	@TableField("is_runway")
	private Integer isRunway;

	/**
	* 跑道长度（如适用） 单位：m，取整数
	*/
	@TableField("rwy")
	private Integer rwy;

	/**
	* 跑道方向（如适用） 单位：m，取整数
	*/
	@TableField("airport_angle")
	private Integer airportAngle;

	/**
	* 跑道宽度（如适用） 起降场跑道方向宽度，单位：m，精确到整体数位置，无方向要求输入NAN
	*/
	@TableField("airport_width")
	private Integer airportWidth;

	/**
	* 图片 存放路径
	*/
	@TableField("picture")
	private String picture;

	/**
	 * 持有人
	 */
	@TableField("source")
	private String source;

	/**
	 * 是否启用
	 */
	@TableField("is_enable")
	private Integer isEnable;

	@TableField(exist = false)
	private DeviceMaker deviceMaker;

	@TableField(exist = false)
	private int isOnline;

}