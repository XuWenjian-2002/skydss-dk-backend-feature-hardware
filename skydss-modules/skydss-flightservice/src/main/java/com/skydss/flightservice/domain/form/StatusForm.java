package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class StatusForm {

	@Schema(description = "id")
	@NotNull(message = "id不能为空")
	private Long id;

	@Schema(description = "状态")
	@NotNull(message = "状态不能为空")
	private Integer status;
}