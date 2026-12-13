package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.ProcessDTO;
import com.sistaaa.erp.masterdata.entity.Process;
import com.sistaaa.erp.masterdata.vo.ProcessVO;

public interface ProcessService extends IService<Process> {

    PageResult<ProcessVO> pageProcesses(PageQueryDTO query);

    ProcessVO getProcess(Long id);

    ProcessVO createProcess(ProcessDTO dto);

    ProcessVO updateProcess(Long id, ProcessDTO dto);

    void deleteProcess(Long id);
}
