package com.skydss.module.skydssdatacenter.utils;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import com.baomidou.mybatisplus.generator.fill.Column;
import com.baomidou.mybatisplus.generator.fill.Property;
import com.skydss.common.core.web.controller.BaseController;

import java.sql.Types;
import java.util.Collections;

public class CodeGenerator {

    public static void main(String[] args) {

        // 使用 FastAutoGenerator 快速配置代码生成器
        FastAutoGenerator.create("jdbc:postgresql://192.168.1.102:30432/skydss_dev?characterEncoding=utf8&serverTimezone=Asia/Shanghai",
                        "postgres",
                        "postgres")
                .globalConfig(builder -> {
                    builder.author("yjh") // 设置作者
                            //.enableSwagger() // 开启 swagger 模式
                            .outputDir("skydss-modules/skydss-flight-manage/src/main/java"); // 输出目录
                })
                .dataSourceConfig(builder ->
                        builder.typeConvertHandler((globalConfig, typeRegistry, metaInfo) -> {
                            int typeCode = metaInfo.getJdbcType().TYPE_CODE;
                            if (typeCode == Types.OTHER) {
                                // 自定义类型转换
                                return DbColumnType.STRING;
                            }
                            return typeRegistry.getColumnType(metaInfo);
                        })
                )
                .packageConfig(builder -> {
                    builder.parent("com.skydss") // 设置父包名
                            .moduleName("flightmanage")
                            .entity("domain") // 设置实体类包名
                            .mapper("mapper") // 设置 Mapper 接口包名
                            .service("service") // 设置 Service 接口包名
                            .serviceImpl("service.impl") // 设置 Service 实现类包名
                            .xml("mapper.flightmanage")// 设置 Mapper XML 文件包名
                            .controller("controller") // 设置 Controller 包名
                            .pathInfo(Collections.singletonMap(OutputFile.xml, "skydss-modules/skydss-flight-manage/src/main/resources/mapper/flightmanage")); // 设置路径配置信息
                })
                .strategyConfig(builder -> {
                    builder.addInclude("flight_demand") // 设置需要生成的表名
                            .entityBuilder()
                            .enableFileOverride()//	覆盖已生成文件
                            //.superClass(BaseEntity.class) //设置父类
                            //.superClass("com.skydss.flightmanage.domain.BaseEntity") //设置父类
                            //.disableSerialVersionUID() //禁用生成 serialVersionUID
                            //.enableChainModel() //开启链式模型
                            .enableLombok()  // 启用 Lombok
                            //.enableRemoveIsPrefix() //	开启 Boolean 类型字段移除 is 前缀
                            .enableTableFieldAnnotation() //开启生成实体时生成字段注解
                            //.enableActiveRecord() //开启 ActiveRecord 模型
                            //.logicDeleteColumnName("deleted") //逻辑删除字段名(数据库字段)
                            //.naming(NamingStrategy.no_change) //数据库表映射到实体的命名策略
                            //.columnNaming(NamingStrategy.underline_to_camel) //	数据库表字段映射到实体的命名策略
                            //.addSuperEntityColumns("created_by", "created_time", "updated_by", "updated_time","remark")
                            //.addIgnoreColumns("age")//	添加忽略字段
                            .addTableFills(new Column("create_time", FieldFill.INSERT))
                            .addTableFills(new Property("updateTime", FieldFill.INSERT_UPDATE))
                            .idType(IdType.AUTO)//	全局主键类型
                            //.formatFileName("%sEntity")//转换文件名称
                            .mapperBuilder()
                            .enableFileOverride()//	覆盖已生成文件
                            .serviceBuilder()
                            .enableFileOverride()
                            .controllerBuilder()
                            .superClass(BaseController.class)
                            .enableFileOverride()//	覆盖已生成文件
                            .enableRestStyle(); // 启用 REST 风格
                })
                //.templateEngine(new FreemarkerTemplateEngine()) // 使用 Freemarker 模板引擎
                .execute(); // 执行生成

    }
}
