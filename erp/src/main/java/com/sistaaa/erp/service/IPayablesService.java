package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Payables;
import com.sistaaa.erp.entity.Payables;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 应付账款表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IPayablesService extends IService<Payables> {

    List<Payables> findAll();

    boolean addPayables(Payables Payables);

    boolean updatePayables(Payables Payables);

    boolean deletePayables(Integer id);
}
