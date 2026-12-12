package com.sistaaa.erp.utils;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.fill.Column;

import java.util.Collections;

public class MyBatisPlusGenerator {

    public static void main(String[] args) {
        // 数据库配置从环境变量读取，避免把口令提交到仓库
        String url = System.getenv().getOrDefault("ERP_DB_URL",
                "jdbc:mysql://localhost:3306/erp_v2?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false");
        String username = System.getenv().getOrDefault("ERP_DB_USERNAME", "root");
        String password = System.getenv().getOrDefault("ERP_DB_PASSWORD", "");
        FastAutoGenerator.create(url, username, password)
                // 全局配置
                .globalConfig(builder -> {
                    builder.outputDir(System.getProperty("user.dir") + "/src/main/java")
                            .author("admin")
                            .disableOpenDir();
                })
                // 包配置
                .packageConfig(builder -> {
                    builder.parent("com.sistaaa.erp")
                            .entity("entity")
//                            .mapper("mapper")
//                            .service("service")
//                            .serviceImpl("service.impl")
//                            .controller("controller")
                            .pathInfo(Collections.singletonMap(OutputFile.xml,
                                    System.getProperty("user.dir") + "/src/main/resources/mapper"));
                })
                // 策略配置
                .strategyConfig(builder -> {
                    builder.addInclude("bom", "customers", "employee_attendance", "employees",
                                    "inventory", "items", "order_costs", "payables", "permission", "po_items", "production",
                                    "production_equipment", "production_log", "production_reports", "purchase_orders",
                                    "receivables", "salary", "sales_orders", "so_items", "stock_movements", "suppliers",
                                    "user_log","users",  "warehouses", "wo_items", "work_orders") // 表名
                            .entityBuilder()
                            .enableLombok()
                            .naming(NamingStrategy.underline_to_camel)
                            .columnNaming(NamingStrategy.underline_to_camel)
                            .addTableFills(
                                    new Column("create_time", FieldFill.INSERT),
                                    new Column("update_time", FieldFill.INSERT_UPDATE)
                            )
                            .enableFileOverride()   // 覆盖生成

                            .controllerBuilder()
                            .enableRestStyle()
                            .mapperBuilder()
                            .enableMapperAnnotation();
                })
                .execute();
    }
}