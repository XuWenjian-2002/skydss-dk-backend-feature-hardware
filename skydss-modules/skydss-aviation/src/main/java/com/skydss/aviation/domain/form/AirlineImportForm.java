package com.skydss.aviation.domain.form;

import lombok.Data;

/**
 * 航线 导入表单
 *
 * @author yuejh
 * @since 2025-06-24
 */
@Data
public class AirlineImportForm {

    private String name;

    private String heightMode;

    private String groundHeight;

    private String longitude;

    private String latitude;

    private String height;

}
