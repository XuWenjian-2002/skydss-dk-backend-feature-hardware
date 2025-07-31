package com.skydss.hardware.domain.form;

import com.skydss.system.api.model.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class TypeQueryForm extends BaseQuery {

	@Schema(description = "状态")
	private String status;

	@Schema(description = "父设备类型")
	private String parentTypeName;
}