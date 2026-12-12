package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Receivables;
import com.sistaaa.erp.entity.Receivables;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 应收账款表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IReceivablesService extends IService<Receivables> {

    List<Receivables> findAll();

    boolean addReceivables(Receivables Receivables);

    boolean updateReceivables(Receivables Receivables);

    boolean deleteReceivables(Integer id);
}
