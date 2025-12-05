package com.skydss.aviation.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "更新名称")
@Data
public class UpdateNameForm {

    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "名称")
    @NotNull(message = "名称不能为空")
    private String name;
}
