package com.skydss.aviation.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 航线添加表单
 *
 * @author yjh
 * @since 2025-06-24
 */
@Data
public class AirlineUpdateForm extends AirlineAddForm {

    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Long id;
}
