package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.WoItems;
import com.sistaaa.erp.mapper.WoItemsMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IWoItemsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 生产工单明细表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class WoItemsServiceImpl extends ServiceImpl<WoItemsMapper, WoItems> implements IWoItemsService {

    @Override
    public List<WoItems> findAll() {
        return list();
    }

    @Override
    public boolean addWoItems(WoItems woItems) {
        return save(woItems);
    }

    @Override
    public boolean updateWoItems(WoItems woItems) {
        if (woItems.getWoItemId() == null) {
            throw new ServiceException("工单明细ID不能为空");
        }
        return updateById(woItems);
    }

    @Override
    public boolean deleteWoItems(Integer id) {
        return removeById(id);
    }
}
