package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.PurchaseOrders;
import com.sistaaa.erp.mapper.PurchaseOrdersMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IPurchaseOrdersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 采购订单表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class PurchaseOrdersServiceImpl extends ServiceImpl<PurchaseOrdersMapper, PurchaseOrders> implements IPurchaseOrdersService {

    @Override
    public List<PurchaseOrders> findAll() {
        return list();
    }

    @Override
    public boolean addPurchaseOrders(PurchaseOrders purchaseOrders) {
        return save(purchaseOrders);
    }

    @Override
    public boolean updatePurchaseOrders(PurchaseOrders purchaseOrders) {
        if (purchaseOrders.getOrderId() == null) {
            throw new ServiceException("采购订单ID不能为空");
        }
        return updateById(purchaseOrders);
    }

    @Override
    public boolean deletePurchaseOrders(Integer id) {
        return removeById(id);
    }
}
