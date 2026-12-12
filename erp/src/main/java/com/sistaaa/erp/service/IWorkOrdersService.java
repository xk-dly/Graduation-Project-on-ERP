package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.WorkOrders;
import com.sistaaa.erp.entity.WorkOrders;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 生产工单表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IWorkOrdersService extends IService<WorkOrders> {

    List<WorkOrders> findAll();

    boolean addWorkOrders(WorkOrders workOrders);

    boolean updateWorkOrders(WorkOrders workOrders);

    boolean deleteWorkOrders(Integer id);
}
