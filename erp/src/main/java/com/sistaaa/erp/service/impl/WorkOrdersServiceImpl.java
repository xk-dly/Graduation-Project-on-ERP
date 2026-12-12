package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.WorkOrders;
import com.sistaaa.erp.mapper.WorkOrdersMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IWorkOrdersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 生产工单表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class WorkOrdersServiceImpl extends ServiceImpl<WorkOrdersMapper, WorkOrders> implements IWorkOrdersService {

    @Override
    public List<WorkOrders> findAll() {
        return list();
    }

    @Override
    public boolean addWorkOrders(WorkOrders workOrders) {
        return save(workOrders);
    }

    @Override
    public boolean updateWorkOrders(WorkOrders workOrders) {
        if (workOrders.getOrderId() == null) {
            throw new ServiceException("工单ID不能为空");
        }
        return updateById(workOrders);
    }

    @Override
    public boolean deleteWorkOrders(Integer id) {
        return removeById(id);
    }
}
