package com.skydss.hardware.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class TypeAddForm {

	@Schema(description = "父类型名称(仅有其它设备、挂载设备)")
	@Length(min = 1, max = 10, message = "父类型名称长度是1到10字符之间")
	private String parentTypeName;

	@Schema(description = "类型名称")
	@Length(min = 1, max = 10, message = "类型名称长度是1到10字符之间")
	private String typeName;
}