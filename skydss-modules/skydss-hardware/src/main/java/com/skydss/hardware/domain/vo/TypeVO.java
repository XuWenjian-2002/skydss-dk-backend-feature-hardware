package com.skydss.hardware.domain.vo;

import com.skydss.hardware.domain.entity.TypeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class TypeVO {

	@Schema(description = "唯一标识")
	private Integer id;

	@Schema(description = "父类型名称(仅有其它设备、挂载设备)")
	private String parentTypeName;

	@Schema(description = "类型名称")
	private String typeName;

	@Schema(description = "状态（1正常 0停用）")
	private Integer status;

	public TypeVO(TypeEntity type) {
		BeanUtils.copyProperties(type, this);
	}
}