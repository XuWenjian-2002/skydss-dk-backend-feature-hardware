package com.skydss.dataaccess.dji.map.model.param;

import com.dji.sdk.cloudapi.flightarea.GeofenceTypeEnum;
import com.skydss.dataaccess.dji.map.model.dto.FlightAreaContent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author sean
 * @version 1.9
 * @date 2023/11/22
 */
@Data
public class PostFlightAreaParam {

    @NotNull
    private String id;

    @NotNull
    private String name;

    @NotNull
    private GeofenceTypeEnum type;

    @NotNull
    @Valid
    private FlightAreaContent content;
}
