package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InspectionForm extends InspectionAddForm {

    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Long id;

}
