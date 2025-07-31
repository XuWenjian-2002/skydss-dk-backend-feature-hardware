package com.skydss.module.skydssdatacenter.aircraft.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("url")
public class UrlEntity {
    private Integer id;
    private String name;
    private Integer parentId;
    private String selectPath;
    private String selectByIdPath;
    private String selectNamePath;
    private String deletePath;
    private String insertPath;
    private String updatePath;
    private String exportPath;
    private String exportByIdPath;
    private String importPath;
    private String importTemplatePath;
    private String notNull;
    private String prop;
    private Integer typeId;
    private Integer classId;
}
