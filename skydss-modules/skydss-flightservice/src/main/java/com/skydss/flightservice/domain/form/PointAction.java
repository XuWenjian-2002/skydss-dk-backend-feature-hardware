package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author yjh
 * @since 2025-07-04
 */
@Data
public class PointAction{

	@Schema(description = "动作编码")
	@NotNull(message = "动作编码不能为空")
	private Integer typeCode;

	@Schema(description = "动作参数")
	private Float param;

}