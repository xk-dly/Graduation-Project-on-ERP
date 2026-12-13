package com.sistaaa.erp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan({"com.sistaaa.erp.mapper", "com.sistaaa.erp.system.mapper", "com.sistaaa.erp.masterdata.mapper", "com.sistaaa.erp.hr.mapper", "com.sistaaa.erp.purchase.mapper", "com.sistaaa.erp.inventory.mapper", "com.sistaaa.erp.production.mapper", "com.sistaaa.erp.finance.mapper", "com.sistaaa.erp.sales.mapper"})
public class ErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(ErpApplication.class, args);
    }

}
