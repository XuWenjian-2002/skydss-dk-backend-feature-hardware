package com.skydss.hardware.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UnbindDeviceForm {

    @Schema(description = "绑定关系ID列表")
    @NotNull(message = "绑定关系ID列表不能为空")
    private List<Long> bindingRelationIds;

}
