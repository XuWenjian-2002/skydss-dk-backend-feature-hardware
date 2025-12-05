package com.skydss.hardware.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-13
 */
@Data
public class ControlBoxUpdateForm extends ControlBoxAddForm {

    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Integer id;
}
