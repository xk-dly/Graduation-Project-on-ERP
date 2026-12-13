package com.sistaaa.erp.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.ShiftDTO;
import com.sistaaa.erp.hr.entity.ScheduleDetail;
import com.sistaaa.erp.hr.entity.Shift;
import com.sistaaa.erp.hr.mapper.ScheduleDetailMapper;
import com.sistaaa.erp.hr.mapper.ShiftMapper;
import com.sistaaa.erp.hr.service.ShiftService;
import com.sistaaa.erp.hr.vo.ShiftVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ShiftServiceImpl extends ServiceImpl<ShiftMapper, Shift> implements ShiftService {

    private final ScheduleDetailMapper scheduleDetailMapper;

    public ShiftServiceImpl(ScheduleDetailMapper scheduleDetailMapper) {
        this.scheduleDetailMapper = scheduleDetailMapper;
    }

    @Override
    public PageResult<ShiftVO> pageShifts(HrQueryDTO query) {
        QueryWrapper<Shift> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("shift_code", keyword).or().like("shift_name", keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByAsc("id");
        Page<Shift> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<ShiftVO> list = result.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public ShiftVO createShift(ShiftDTO dto) {
        if (count(new QueryWrapper<Shift>().eq("shift_code", dto.getShiftCode())) > 0) {
            throw new ServiceException("班次编码已存在");
        }
        Shift shift = new Shift();
        shift.setRecordId(RecordIdGenerator.generate("shifts", dto.getShiftCode()));
        apply(shift, dto);
        save(shift);
        return toVO(shift);
    }

    @Override
    @Transactional
    public ShiftVO updateShift(Long id, ShiftDTO dto) {
        Shift shift = getById(id);
        if (shift == null) {
            throw new ServiceException("班次不存在");
        }
        if (!shift.getShiftCode().equals(dto.getShiftCode())
                && count(new QueryWrapper<Shift>().eq("shift_code", dto.getShiftCode())) > 0) {
            throw new ServiceException("班次编码已存在");
        }
        apply(shift, dto);
        updateById(shift);
        return toVO(shift);
    }

    @Override
    @Transactional
    public void deleteShift(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("班次不存在");
        }
        if (scheduleDetailMapper.selectCount(new QueryWrapper<ScheduleDetail>().eq("shift_id", id)) > 0) {
            throw new ServiceException("班次已被排班引用，不能删除");
        }
        removeById(id);
    }

    private void apply(Shift shift, ShiftDTO dto) {
        shift.setShiftCode(dto.getShiftCode());
        shift.setShiftName(dto.getShiftName());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setRestMinutes(dto.getRestMinutes() == null ? 0 : dto.getRestMinutes());
        shift.setIsCrossDay(dto.getIsCrossDay() == null ? 0 : dto.getIsCrossDay());
        shift.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        shift.setRemark(dto.getRemark());
    }

    private ShiftVO toVO(Shift shift) {
        ShiftVO vo = new ShiftVO();
        vo.setId(shift.getId());
        vo.setRecordId(shift.getRecordId());
        vo.setShiftCode(shift.getShiftCode());
        vo.setShiftName(shift.getShiftName());
        vo.setStartTime(shift.getStartTime());
        vo.setEndTime(shift.getEndTime());
        vo.setRestMinutes(shift.getRestMinutes());
        vo.setIsCrossDay(shift.getIsCrossDay());
        vo.setStatus(shift.getStatus());
        vo.setRemark(shift.getRemark());
        return vo;
    }
}
