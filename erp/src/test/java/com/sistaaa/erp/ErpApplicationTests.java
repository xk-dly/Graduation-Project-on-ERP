package com.sistaaa.erp;

import com.sistaaa.erp.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest
class ErpApplicationTests {

    @Autowired
    IBomService iBomService;
    @Autowired
    IItemsService iItemsService;
    @Autowired
    ICustomersService iCustomersService;
    @Autowired
    ISoItemsService iSoItemsService;
    @Autowired
    ISalesOrdersService iSalesOrdersService;
    @Autowired
    IBomService ibomService;

    @Test
    void contextLoads() {
    }



}
