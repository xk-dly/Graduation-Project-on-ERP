package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.StockMovements;
import com.sistaaa.erp.entity.StockMovements;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 库存流水表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IStockMovementsService extends IService<StockMovements> {

    List<StockMovements> findAll();

    boolean addStockMovements(StockMovements stockMovements);

    boolean updateStockMovements(StockMovements stockMovements);

    boolean deleteStockMovements(Integer id);
}
