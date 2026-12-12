package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.StockMovements;
import com.sistaaa.erp.mapper.StockMovementsMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IStockMovementsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 库存流水表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class StockMovementsServiceImpl extends ServiceImpl<StockMovementsMapper, StockMovements> implements IStockMovementsService {

    @Override
    public List<StockMovements> findAll() {
        return list();
    }

    @Override
    public boolean addStockMovements(StockMovements stockMovements) {
        return save(stockMovements);
    }

    @Override
    public boolean updateStockMovements(StockMovements stockMovements) {
        if (stockMovements.getMovementId() == null) {
            throw new ServiceException("库存流水ID不能为空");
        }
        return updateById(stockMovements);
    }

    @Override
    public boolean deleteStockMovements(Integer id) {
        return removeById(id);
    }
}
