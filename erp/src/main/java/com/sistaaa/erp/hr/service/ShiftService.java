package com.sistaaa.erp.hr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.ShiftDTO;
import com.sistaaa.erp.hr.entity.Shift;
import com.sistaaa.erp.hr.vo.ShiftVO;

public interface ShiftService extends IService<Shift> {

    PageResult<ShiftVO> pageShifts(HrQueryDTO query);

    ShiftVO createShift(ShiftDTO dto);

    ShiftVO updateShift(Long id, ShiftDTO dto);

    void deleteShift(Long id);
}
