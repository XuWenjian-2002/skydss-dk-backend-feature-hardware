package com.skydss.system.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.annotation.Excel;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 租户表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-03-11
 */

@Data
@TableName("sys_tenant")
public class SysTenant implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 租户ID;唯一标识（UUID或自增ID）
	 */
	@TableId(value = "tenant_id", type = IdType.ASSIGN_UUID)
	@TableField("tenant_id")
	@Excel(name = "租户ID;唯一标识（UUID或自增ID）")
	private String tenantId;

	/**
	 * 租户名称	;公司/机构名称（如“XX科技”）
	 */
	@TableField("tenant_name")
	@Excel(name = "租户名称	;公司/机构名称（如“XX科技”）")
	private String tenantName;

	/**
	 * 租户管理员账号;初始管理员账号（绑定用户表）
	 */
	@TableField("tenant_administrator")
	@Excel(name = "租户管理员账号;初始管理员账号（绑定用户表）")
	private Integer tenantAdministrator;

	/**
	 * 联系人姓名;租户对接人
	 */
	@TableField("tenant_contact_name")
	@Excel(name = "联系人姓名;租户对接人")
	private String tenantContactName;

	/**
	 * 联系人电话;租户联系方式
	 */
	@TableField("tenant_phone")
	@Excel(name = "联系人电话;租户联系方式")
	private String tenantPhone;

	/**
	 * 邮箱;租户联系方式
	 */
	@TableField("tenant_mail")
	@Excel(name = "邮箱;租户联系方式")
	private String tenantMail;

	/**
	 * 租户状态;启用/停用/试用
	 */
	@TableField("tenant_state")
	@Excel(name = "租户状态;启用/停用/试用")
	private String tenantState;

	/**
	 * 生效时间;服务开始时间
	 */
	@TableField("tenant_start_time")
	@Excel(name = "生效时间;服务开始时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date tenantStartTime;

	/**
	 * 到期时间;服务截止时间
	 */
	@TableField("tenant_end_time")
	@Excel(name = "到期时间;服务截止时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date tenantEndTime;

	/**
	 * 最大用户数;允许创建的用户总数限制
	 */
	@TableField("tenant_max_user")
	@Excel(name = "最大用户数;允许创建的用户总数限制	")
	private String tenantMaxUser;

	/**
	 * 存储空间配额;文件存储容量上限（如100GB）
	 */
	@TableField("tenant_max_space")
	@Excel(name = "存储空间配额;文件存储容量上限（如100GB）")
	private String tenantMaxSpace;

	/**
	 * 自定义字段;根据业务扩展（如行业类型、区域）
	 */
	@TableField("tenant_extend")
	@Excel(name = "自定义字段;根据业务扩展（如行业类型、区域）")
	private String tenantExtend;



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