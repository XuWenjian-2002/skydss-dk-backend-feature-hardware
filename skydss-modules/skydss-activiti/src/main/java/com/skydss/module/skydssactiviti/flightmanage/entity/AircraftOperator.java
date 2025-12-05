package com.skydss.module.skydssactiviti.flightmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.module.skydssactiviti.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 无人机操控员登记信息
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-14
 */

@Data
@TableName("aircraft_operator")
public class AircraftOperator extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	private String id;

	/**
	* 类别
	*/
	@TableField("type")
	private String type;

	/**
	* 操控员执照编号
	*/
	@TableField("license_no")
	private String licenseNo;

	/**
	* 操控员用户姓名
	*/
	@TableField("user_name")
	private String userName;

	/**
	* 操控员执照种类
	*/
	@TableField("license_type_code")
	private String licenseTypeCode;

	/**
	* 类别等级
	*/
	@TableField("category_level")
	private String categoryLevel;

	/**
	* 级别等级
	*/
	@TableField("grade_level")
	private String gradeLevel;

	/**
	* 超视距等级
	*/
	@TableField("beyond_visual_range_level")
	private String beyondVisualRangeLevel;

	/**
	* 教员等级
	*/
	@TableField("instructor_level")
	private String instructorLevel;

	/**
	* 签发日期
	*/
	@TableField("issue_date")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date issueDate;

	/**
	* 失效日期
	*/
	@TableField("expiration_date")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date expirationDate;

	/**
	* 联系电话
	*/
	@TableField("tel")
	private String tel;

	/**
	* 操控员类型
	*/
	@TableField("operator_type_code")
	private String operatorTypeCode;

	/**
	* 操控员执照图片;存放路径
	*/
	@TableField("license")
	private String license;

	/**
	* 操控员执照有效期
	*/
	@TableField("license_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date licenseTime;

	/**
	* 是否有违法违规记录
	*/
	@TableField("is_illegal_record")
	private String isIllegalRecord;

	/**
	 * 证件类型  1>身份证 2>护照 3>军官证
	 */
	@TableField("document_type")
	private String documentType;

	/**
	 * 证件编号
	 */
	@TableField("document_number")
	private String documentNumber;


}