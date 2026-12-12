package com.sistaaa.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sistaaa.erp.dto.SalesDTO;
import com.sistaaa.erp.entity.SalesOrders;
import com.sistaaa.erp.entity.SoItems;
import com.sistaaa.erp.mapper.SalesOrdersMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.ISalesOrdersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.service.ISoItemsService;
import com.sistaaa.erp.vo.soiVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 销售订单表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class SalesOrdersServiceImpl extends ServiceImpl<SalesOrdersMapper, SalesOrders> implements ISalesOrdersService {

    @Autowired
    private SalesOrdersMapper salesOrdersMapper;
    @Autowired
    ISoItemsService soItemsService;
    @Autowired
    private ISoItemsService iSoItemsService;

    @Override
    public List<SalesOrders> findAll() {
        return list();
    }

    @Override
    public List<soiVO> findAllSalesOrdersItems() {
        return salesOrdersMapper.getSalesOrdersItems();
    }

    @Override
    public long findInOrderNo(String orderNo) {
        QueryWrapper<SalesOrders> queryWrapper = new QueryWrapper<SalesOrders>();
        queryWrapper.eq("order_no", orderNo);
        return count(queryWrapper);
    }

    @Override
    public Integer findIdByOrderNo(String orderNo) {
        QueryWrapper<SalesOrders> queryWrapper = new QueryWrapper<SalesOrders>();
        queryWrapper.eq("order_no", orderNo);
        SalesOrders so = getOne(queryWrapper, false);
        return so.getOrderId();
    }

    @Override
    public BigDecimal getPriceByOrderId(Integer orderId) {
        List<SoItems> so = soItemsService.findByOrderId(orderId);
//        System.out.println("222" + so);
        BigDecimal priceSum = new BigDecimal(0);
        for (SoItems soItems : so) {
            priceSum = priceSum.add(soItems.getAmount());
        }
        return priceSum;
    }

    @Override
    public SalesOrders getSalesOrdersByOrderNo(String orderNo) {
        QueryWrapper<SalesOrders> queryWrapper = new QueryWrapper<SalesOrders>();
        queryWrapper.eq("order_no", orderNo);
        return getOne(queryWrapper, false);
    }

    @Override
    public boolean addSalesOrdersItem(SalesDTO salesDTO) {
        // 判断该订单是否存在 用唯一标识订单编号OrderNo
        if (findInOrderNo(salesDTO.getOrderNo()) == 0){
            SalesOrders so = new SalesOrders();
            so.setOrderNo(salesDTO.getOrderNo());
            so.setCustomerId(salesDTO.getCustomerId());
            so.setOrderDate(salesDTO.getOrderDate());
            so.setExpectedDate(salesDTO.getExpectedDate());
            so.setStatus(salesDTO.getStatus());
            so.setOperatorId(salesDTO.getCustomerId());
            so.setRemark(salesDTO.getSoRemark());
            addSalesOrders(so);
        }
        // 获取id 然后add订单明细
        Integer orderId = findIdByOrderNo(salesDTO.getOrderNo());
        // 转化为soitems实体类
        SoItems soItems = new SoItems();
        soItems.setOrderId(orderId);
        soItems.setItemId(salesDTO.getItemId());
        soItems.setQuantity(salesDTO.getQuantity());
        soItems.setUnitPrice(salesDTO.getPrice());
        soItems.setAmount(salesDTO.getPrice().multiply(BigDecimal.valueOf(salesDTO.getQuantity())));
        soItems.setShippedQuantity(salesDTO.getShippedQuantity());
        soItems.setRemark(salesDTO.getRemark());
        soItemsService.addSoItems(soItems);

        // 计算订单总计金额
        SalesOrders so = getSalesOrdersByOrderNo(salesDTO.getOrderNo());
        so.setTotalAmount(getPriceByOrderId(orderId));
//        System.out.println("so这里：" + so);
        return updateSalesOrders(so);
    }

    @Override
    public boolean addSalesOrders(SalesOrders salesOrders) {
        return save(salesOrders);
    }

    @Override
    public boolean updateSalesOrders(SalesOrders salesOrders) {
        if (salesOrders.getOrderId() == null) {
            throw new ServiceException("销售订单ID不能为空");
        }
        return updateById(salesOrders);
    }

    @Override
    public boolean updateSalesOrdersItem(List<SalesDTO> salesDTOList) {
        SalesDTO one = salesDTOList.get(0);
        Integer orderId = one.getOrderId();

        // 加算子表金额 最后添加到主表上
        BigDecimal priceSum = new BigDecimal(0);
        // 提炼子表为List<SoItems>集合
        List<SoItems> soItemsList = new ArrayList<>();
        for (SalesDTO salesDTO : salesDTOList) {
            SoItems soItems = new SoItems();
            soItems.setSoItemId(salesDTO.getSoId());
            soItems.setOrderId(orderId);
            soItems.setItemId(salesDTO.getItemId());
            soItems.setQuantity(salesDTO.getQuantity());
            soItems.setUnitPrice(salesDTO.getPrice());
            soItems.setAmount(salesDTO.getPrice().multiply(BigDecimal.valueOf(salesDTO.getQuantity())));
            priceSum = priceSum.add(soItems.getAmount());
            soItems.setShippedQuantity(salesDTO.getShippedQuantity());
            soItems.setRemark(salesDTO.getRemark());
            soItemsList.add(soItems);
        }

        // 提炼主表 加上金额
        SalesOrders so = new SalesOrders();
        so.setOrderId(orderId);
        so.setOrderNo(one.getOrderNo());
        so.setCustomerId(one.getCustomerId());
        so.setOrderDate(one.getOrderDate());
        so.setExpectedDate(one.getExpectedDate());
        so.setTotalAmount(priceSum);    // 子表已经提炼完 填入总金额
        so.setStatus(one.getStatus());
        so.setOperatorId(one.getSalesEmployeeId());
        so.setRemark(one.getSoRemark());

//        System.out.println("soItemsList:" + soItemsList);
//        System.out.println("so:" + so);
        // 获取旧子集的soItemId
        List<SoItems> oldSoItemsList = iSoItemsService.findByOrderId(orderId);
        List<Integer> oldId = new ArrayList<>();
        for (SoItems soItems : oldSoItemsList) {
            oldId.add(soItems.getSoItemId());
        }
        // 转化为唯一的set集合
        Set<Integer> oldIdSet = new HashSet<>(oldId);
        for (SoItems soItems : soItemsList) {
            if (oldIdSet.contains(soItems.getSoItemId())) {     //如果在里面 更新
                iSoItemsService.updateSoItems(soItems);
                oldIdSet.remove(soItems.getSoItemId());         //更新完删除
            } else {
                iSoItemsService.addSoItems(soItems);            //id为null进这新增
            }
        }
        for (Integer soItemId : oldIdSet) {                     //若还有 说明需要删除
            iSoItemsService.deleteSoItems(soItemId);
        }
        return true;
    }

    @Override
    public boolean deleteSalesOrders(Integer id) {
        List<Integer> ids = soItemsService.getIdByOrderId(id);
        for (Integer soId : ids) {
            soItemsService.removeById(soId);
        }
        return removeById(id);
    }
}
