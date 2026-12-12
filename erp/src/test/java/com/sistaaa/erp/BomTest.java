package com.sistaaa.erp;

import com.sistaaa.erp.service.IBomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class BomTest {

    @Autowired
    IBomService iBomService;

    @Test
    public void getAll(){
        System.out.println("````````````````````````````````````````````````````````````````````````");
        iBomService.getAll();
        System.out.println("````````````````````````````````````````````````````````````````````````");
    }
}
