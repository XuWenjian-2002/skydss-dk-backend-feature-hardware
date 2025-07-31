package com.skydss.dataaccess.dji.log.model.param;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * @version 1.2
 */
@Data
public class LogsFileUpdateParam {

    private String status;

    @JsonProperty("module_list")
    private List<String> deviceModelDomainList;

}
