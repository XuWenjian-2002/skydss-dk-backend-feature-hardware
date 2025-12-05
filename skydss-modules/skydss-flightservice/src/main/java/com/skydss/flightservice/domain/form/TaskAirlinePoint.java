package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author yjh
 * @since 2025-07-04
 */
@Data
public class TaskAirlinePoint{

	@Schema(description = "航点顺序")
	@NotNull(message = "航点顺序不能为空")
	@Min(value = 1, message = "航点顺序最小值为1")
	private Integer sequence;

	@Schema(description = "飞行速度")
	@Min(value = 0, message = "飞行速度最小值为0")
	@Max(value = 15, message = "飞行速度最大值为15")
	private Float speed;

	@Schema(description = "航点动作数组")
	private List<PointActionForm> actions;

}