package com.skydss.system.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.annotation.Excel;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 公司表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-03-11
 */

@Data
@TableName("sys_company")
public class SysCompany implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 企业ID;唯一标识
	 */
	@TableId(value = "company_id", type = IdType.ASSIGN_ID)
	@TableField("company_id")
	@Excel(name = "企业ID;唯一标识")
	private String companyId;

	/**
	 * 企业名称;	企业全称（如“XX有限公司”）
	 */
	@TableField("company_name")
	@Excel(name = "企业名称;	企业全称（如“XX有限公司”）")
	private String companyName;

	/**
	 * 企业Logo	图片URL或上传控件（存储路径）
	 */
	@TableField("company_logo")
	@Excel(name = "企业Logo	图片URL或上传控件（存储路径）")
	private String companyLogo;

	/**
	 * 统一社会信用代码	企业营业执照编号
	 */
	@TableField("company_code")
	@Excel(name = "统一社会信用代码	企业营业执照编号")
	private String companyCode;

	/**
	 * 联系信息	企业地址	省市区+详细地址
	 */
	@TableField("company_address")
	@Excel(name = "联系信息	企业地址	省市区+详细地址")
	private String companyAddress;

	/**
	 * 联系电话	企业对外联系电话
	 */
	@TableField("phone")
	@Excel(name = "联系电话	企业对外联系电话")
	private String phone;

	/**
	 * 层级关系	所属租户ID	关联租户表的外键（1个租户对应N个企业）
	 */
	@TableField("tenant_id")
	@Excel(name = "层级关系	所属租户ID	关联租户表的外键（1个租户对应N个企业）")
	private String tenantId;

	/**
	 * 扩展信息	机构描述	职责说明或备注信息
	 */
	@TableField("remark")
	@Excel(name = "扩展信息	部门描述	职责说明或备注信息")
	private String remark;

	/**
	 * 创建者
	 */
	@TableField(value = "create_by", fill = FieldFill.INSERT)
	@Excel(name = "创建者")
	private Long createBy;

	/**
	 * 创建时间
	 */
	@TableField(value = "create_time", fill = FieldFill.INSERT)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "创建时间")
	private Date createTime;

	/**
	 * 更新者
	 */
	@TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
	@Excel(name = "创建者")
	private Long updateBy;

	/**
	 * 更新时间
	 */
	@TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "更新时间")
	private Date updateTime;

	/**
	 * 删除标记
	 */
	@TableLogic(value = "0",delval = "1")
	@TableField(value = "deleted", fill = FieldFill.INSERT)
	@Excel(name = "删除标记")
	private Integer deleted;

	/**
	 * 上一级公司
	 */
	@TableField("company_parent_id")
	@Excel(name = "上一级公司")
	private String companyParentId;

	@TableField(exist = false)
	private SysTenant sysTenant;

}