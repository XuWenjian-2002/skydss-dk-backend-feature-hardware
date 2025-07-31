package com.skydss.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 新部门表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-03-17
 */

@Data
@TableName("sys_dept_new")
public class SysDeptNew implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 基本信息	部门ID	唯一标识
	*/
	@TableId(value = "dept_id", type = IdType.ASSIGN_UUID)
	@TableField("dept_id")
	@Excel(name = "基本信息	部门ID	唯一标识")
	private String deptId;

	/**
	* 部门名称	部门全称（如“技术部-后端组”）
	*/
	@TableField("dept_name")
	@Excel(name = "部门名称	部门全称（如“技术部-后端组”）")
	private String deptName;

	/**
	* 部门编码	层级编码（如“DEP-001”）用于快速识别
	*/
	@TableField("dept_code")
	@Excel(name = "部门编码	层级编码（如“DEP-001”）用于快速识别")
	private String deptCode;

	/**
	* 层级关系	上级部门ID	树形结构中的父节点ID（根部门ID为空）
	*/
	@TableField("parent_id")
	@Excel(name = "层级关系	上级部门ID	树形结构中的父节点ID（根部门ID为空）")
	private String deptParentId;

	/**
	* 所属企业ID	关联企业表的外键
	*/
	@TableField("company_id")
	@Excel(name = "所属企业ID	关联企业表的外键")
	private String companyId;

	/**
	 * 负责人	负责人姓名
	 */
	@TableField("principal")
	@Excel(name = "负责人姓名")
	private String principal;

	/**
	 * 负责人联系电话	负责人联系电话
	 */
	@TableField("phone")
	@Excel(name = "负责人联系电话")
	private String phone;

	/**
	* 负责人信息	负责人ID	关联用户表中的用户ID（部门主管）
	*/
	@TableField("user_id")
	@Excel(name = "负责人信息	负责人ID	关联用户表中的用户ID（部门主管）")
	private Integer userId;

	/**
	* 扩展信息	部门描述	职责说明或备注信息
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


}