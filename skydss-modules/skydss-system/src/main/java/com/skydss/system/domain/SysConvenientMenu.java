package com.skydss.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 便捷菜单权限表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-30
 */

@Data
@TableName("sys_convenient_menu")
public class SysConvenientMenu  implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 菜单ID
	*/
	@TableId(value = "menu_id", type = IdType.ASSIGN_ID)
	@TableField("menu_id")
	private Long menuId;

	/**
	* 菜单名称
	*/
	@TableField("menu_name")
	private String menuName;

	/**
	* 父菜单ID
	*/
	@TableField("parent_id")
	private Long parentId;

	/**
	* 显示顺序
	*/
	@TableField("order_num")
	private Integer orderNum;

	/**
	* 路由地址
	*/
	@TableField("path")
	private String path;

	/**
	* 组件路径
	*/
	@TableField("component")
	private String component;

	/**
	* 是否为外链（0是 1否）
	*/
	@TableField("is_frame")
	private String isFrame;

	/**
	* 是否缓存（0缓存 1不缓存）
	*/
	@TableField("is_cache")
	private String isCache;

	/**
	* 菜单类型（M目录 C菜单 F按钮）
	*/
	@TableField("menu_type")
	private Object menuType;

	/**
	* 菜单状态（0显示 1隐藏）
	*/
	@TableField("visible")
	private Object visible;

	/**
	* 菜单状态（0正常 1停用）
	*/
	@TableField("status")
	private Object status;

	/**
	* 权限标识
	*/
	@TableField("perms")
	private String perms;

	/**
	* 菜单图标
	*/
	@TableField("icon")
	private String icon;

	/**
	 * 备注
	 */
	@TableField("remark")
	private String remark;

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
	private Date createTime;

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
	private Date updateTime;

	/**
	 * 删除标记
	 */
	@TableLogic(value = "0",delval = "1")
	@TableField(value = "deleted", fill = FieldFill.INSERT)
	private Integer deleted;


	/** 子菜单 */
	@TableField(exist = false)
	private List<SysConvenientMenu> children = new ArrayList<SysConvenientMenu>();
}