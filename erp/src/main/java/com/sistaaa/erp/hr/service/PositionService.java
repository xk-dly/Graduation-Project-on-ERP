package com.sistaaa.erp.hr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.PositionDTO;
import com.sistaaa.erp.hr.entity.Position;
import com.sistaaa.erp.hr.vo.PositionVO;

public interface PositionService extends IService<Position> {

    PageResult<PositionVO> pagePositions(HrQueryDTO query);

    PositionVO createPosition(PositionDTO dto);

    PositionVO updatePosition(Long id, PositionDTO dto);

    void deletePosition(Long id);
}
