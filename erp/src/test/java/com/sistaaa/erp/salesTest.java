package com.sistaaa.erp;

import com.sistaaa.erp.dto.SalesDTO;
import com.sistaaa.erp.entity.SoItems;
import com.sistaaa.erp.service.IBomService;
import com.sistaaa.erp.service.ISalesOrdersService;
import com.sistaaa.erp.service.ISoItemsService;
import com.sistaaa.erp.vo.soiVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class salesTest {

    @Autowired
    ISalesOrdersService iSalesOrdersService;
    @Autowired
    ISoItemsService iSoItemsService;
    @Autowired
    IBomService ibomService;

    @Test
    void findAll() {
        List<soiVO> list = iSalesOrdersService.findAllSalesOrdersItems();
//        List<BomVO> list = iBomService.getAll();
        System.out.println("````````````````````````````````````````````````````````````````````````");
        list.forEach(System.out::println);
        System.out.println("````````````````````````````````````````````````````````````````````````");
    }

    @Test
    void addSoItems() {
        SoItems soItems = new SoItems();
        soItems.setOrderId(3);
        soItems.setItemId(11);
        soItems.setQuantity(10);
        soItems.setUnitPrice(BigDecimal.valueOf(20));
        soItems.setAmount(BigDecimal.valueOf(200));
        soItems.setShippedQuantity(0);
        boolean flag = iSoItemsService.addSoItems(soItems);

        System.out.println("````````````````````````````````````````````````````````````````````````");
        System.out.println(flag);
        System.out.println("````````````````````````````````````````````````````````````````````````");
    }

    @Test
    void addSales(){
        SalesDTO sales =  new SalesDTO();
//        sales.setSoId(3);
        sales.setCustomerId(3);
        sales.setSalesEmployeeId(3);
        sales.setOrderNo("SO26052101");
//        sales.setOrderNo("SO25030101");
        sales.setOrderDate(LocalDateTime.of(2026, 5, 20, 14, 30, 56));
        sales.setExpectedDate(LocalDateTime.of(2026, 5, 22, 14, 30, 56));
        sales.setStatus((byte) 0);
        sales.setSoRemark("订单总备注");
        sales.setItemId(11);
        sales.setPrice(BigDecimal.valueOf(10));
        sales.setQuantity(10);
        sales.setShippedQuantity(0);
        sales.setRemark("物品信息子备注");


        System.out.println("````````````````````````````````````````````````````````````````````````");
        iSalesOrdersService.addSalesOrdersItem(sales);
        System.out.println("````````````````````````````````````````````````````````````````````````");
    }

    @Test
    void updateSales(){
        // 模拟前端传入更改后的数据集 支持新的订单详细子集（无soItemId）
        List<SalesDTO> salesDTOS = new ArrayList<>();
        List<soiVO> soi =  iSalesOrdersService.findAllSalesOrdersItems();
        soi = soi.stream().filter(so -> so.getOrderNo().equals("SO26052101")).toList();
        for (soiVO soiVO : soi) {
            SalesDTO sa = new SalesDTO();
            sa.setOrderId(soiVO.getOrderId());
            sa.setCustomerId(soiVO.getCustomerId());
            sa.setSalesEmployeeId(soiVO.getSalesEmployeeId());
            sa.setOrderNo(soiVO.getOrderNo());
            sa.setOrderDate(soiVO.getOrderDate());
            sa.setExpectedDate(soiVO.getExpectedDate());
            sa.setStatus((byte) 0);
            sa.setSoRemark(soiVO.getSoRemark());
            sa.setSoId(soiVO.getOrderItemId());
            sa.setItemId(soiVO.getProductId());
            sa.setPrice(soiVO.getUnitPrice());
            sa.setQuantity(soiVO.getQuantity());
            sa.setShippedQuantity(soiVO.getShippedQuantity());
            sa.setRemark("修改后的子备注");
            salesDTOS.add(sa);
        }

        System.out.println("````````````````````````````````````````````````````````````````````````");
        iSalesOrdersService.updateSalesOrdersItem(salesDTOS);
//        salesDTOS.forEach(System.out::println);
        System.out.println("````````````````````````````````````````````````````````````````````````");
    }

    @Test
    void deleteSales(){
        String OrderNo = "SO26052101";
        iSalesOrdersService.deleteSalesOrders(iSalesOrdersService.findIdByOrderNo(OrderNo));
    }
}
