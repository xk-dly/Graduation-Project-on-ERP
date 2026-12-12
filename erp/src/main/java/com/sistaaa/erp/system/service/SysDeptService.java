package com.sistaaa.erp.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.system.dto.DeptDTO;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.vo.DeptVO;

import java.util.List;

public interface SysDeptService extends IService<SysDept> {

    List<DeptVO> tree();

    DeptVO createDept(DeptDTO dto);

    DeptVO updateDept(Long id, DeptDTO dto);

    void deleteDept(Long id);
}
