package com.skydss.dataaccessplatform.flision.dto;

import com.skydss.dataaccessplatform.flision.entity.FlisionRc;
import lombok.Data;

import java.util.List;

/**
 * @author: liyuanmin
 * @Date: 2024-11-21-17:46
 */
@Data
public class FlisionRcData {
    private List<FlisionRc> content;
    private int number;
    private int size;
    private String totalElements;

}
