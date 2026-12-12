package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Receivables;
import com.sistaaa.erp.mapper.ReceivablesMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IReceivablesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 应收账款表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class ReceivablesServiceImpl extends ServiceImpl<ReceivablesMapper, Receivables> implements IReceivablesService {

    @Override
    public List<Receivables> findAll() {
        return list();
    }

    @Override
    public boolean addReceivables(Receivables receivables) {
        return save(receivables);
    }

    @Override
    public boolean updateReceivables(Receivables receivables) {
        if (receivables.getReceivableId() == null) {
            throw new ServiceException("应收账款ID不能为空");
        }
        return updateById(receivables);
    }

    @Override
    public boolean deleteReceivables(Integer id) {
        return removeById(id);
    }
}
