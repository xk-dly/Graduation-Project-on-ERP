package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Payables;
import com.sistaaa.erp.mapper.PayablesMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IPayablesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 应付账款表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class PayablesServiceImpl extends ServiceImpl<PayablesMapper, Payables> implements IPayablesService {

    @Override
    public List<Payables> findAll() {
        return list();
    }

    @Override
    public boolean addPayables(Payables payables) {
        return save(payables);
    }

    @Override
    public boolean updatePayables(Payables payables) {
        if (payables.getPayableId() == null) {
            throw new ServiceException("应付账款ID不能为空");
        }
        return updateById(payables);
    }

    @Override
    public boolean deletePayables(Integer id) {
        return removeById(id);
    }
}
