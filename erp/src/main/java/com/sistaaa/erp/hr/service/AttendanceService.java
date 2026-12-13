package com.sistaaa.erp.hr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.AttendanceDTO;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.entity.Attendance;
import com.sistaaa.erp.hr.vo.AttendanceVO;

public interface AttendanceService extends IService<Attendance> {

    PageResult<AttendanceVO> pageAttendance(HrQueryDTO query);

    AttendanceVO createAttendance(AttendanceDTO dto);

    AttendanceVO updateAttendance(Long id, AttendanceDTO dto);

    void deleteAttendance(Long id);
}
