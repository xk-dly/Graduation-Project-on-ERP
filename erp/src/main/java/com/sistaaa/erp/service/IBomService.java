package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Bom;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.vo.BomItemsVo;

import java.util.List;


/**
 * <p>
 * BOM 表（父件与子件的关系） 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IBomService extends IService<Bom> {

    List<Bom> findAll();

    List<BomItemsVo> getAll();

    boolean addBom(Bom bom);

    boolean updateBom(Bom bom);

    boolean deleteBom(Integer id);

}
