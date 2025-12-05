package com.skydss.flightservice.domain.form;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlightServiceTemplateUpdateForm extends FlightServiceTemplateForm {

    @Schema(description = "模板ID")
    @NotNull(message = "模板ID不能为空")
    private Integer id;
}