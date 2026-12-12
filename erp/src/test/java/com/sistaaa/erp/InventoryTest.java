package com.sistaaa.erp;

import com.sistaaa.erp.entity.Inventory;
import com.sistaaa.erp.service.IInventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class InventoryTest {

    @Autowired
    IInventoryService inventoryService;

    @Test
    public void findAllInventory() {
        List<Inventory> itList = inventoryService.findAll();
        System.out.println("````````````````````````````````````````````````````````````````````````");
        itList.forEach(System.out::println);
        System.out.println("````````````````````````````````````````````````````````````````````````");
    }
}
