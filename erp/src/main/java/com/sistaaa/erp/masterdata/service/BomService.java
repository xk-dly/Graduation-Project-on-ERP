package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.BomDTO;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.entity.Bom;
import com.sistaaa.erp.masterdata.vo.BomVO;

import java.util.List;

public interface BomService extends IService<Bom> {

    PageResult<BomVO> pageBoms(PageQueryDTO query);

    BomVO getBom(Long id);

    BomVO createBom(BomDTO dto);

    BomVO updateBom(Long id, BomDTO dto);

    void deleteBom(Long id);

    void batchDelete(List<Long> ids);
}
