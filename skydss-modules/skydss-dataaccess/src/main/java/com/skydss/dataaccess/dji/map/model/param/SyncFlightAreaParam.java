package com.skydss.dataaccess.dji.map.model.param;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author sean
 * @version 1.9
 * @date 2023/11/22
 */
@Data
public class SyncFlightAreaParam {

    @NotNull
    @JsonProperty("device_sn")
    private List<String> deviceSns;

}
