package com.sistaaa.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.system.dto.DeptDTO;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.entity.SysUser;
import com.sistaaa.erp.system.mapper.SysDeptMapper;
import com.sistaaa.erp.system.mapper.SysUserMapper;
import com.sistaaa.erp.system.service.SysDeptService;
import com.sistaaa.erp.system.vo.DeptVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    private final SysUserMapper userMapper;

    public SysDeptServiceImpl(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public List<DeptVO> tree() {
        List<SysDept> all = list(new QueryWrapper<SysDept>().orderByAsc("sort_order", "id"));
        Map<Long, DeptVO> map = new LinkedHashMap<>();
        for (SysDept dept : all) {
            map.put(dept.getId(), toVO(dept));
        }
        List<DeptVO> roots = new ArrayList<>();
        for (DeptVO vo : map.values()) {
            Long parentId = vo.getParentId();
            if (parentId == null || parentId == 0 || !map.containsKey(parentId)) {
                roots.add(vo);
            } else {
                DeptVO parent = map.get(parentId);
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(vo);
            }
        }
        return roots;
    }

    @Override
    @Transactional
    public DeptVO createDept(DeptDTO dto) {
        if (count(new QueryWrapper<SysDept>().eq("dept_code", dto.getDeptCode())) > 0) {
            throw new ServiceException("部门编码已存在");
        }
        checkParent(dto.getParentId());
        SysDept dept = new SysDept();
        dept.setRecordId(RecordIdGenerator.generate("sys_dept", dto.getDeptCode()));
        apply(dept, dto);
        save(dept);
        return toVO(dept);
    }

    @Override
    @Transactional
    public DeptVO updateDept(Long id, DeptDTO dto) {
        SysDept dept = getById(id);
        if (dept == null) {
            throw new ServiceException("部门不存在");
        }
        if (!dept.getDeptCode().equals(dto.getDeptCode())
                && count(new QueryWrapper<SysDept>().eq("dept_code", dto.getDeptCode())) > 0) {
            throw new ServiceException("部门编码已存在");
        }
        if (dto.getParentId() != null && dto.getParentId().equals(id)) {
            throw new ServiceException("上级部门不能是自己");
        }
        checkParent(dto.getParentId());
        apply(dept, dto);
        updateById(dept);
        return toVO(dept);
    }

    @Override
    @Transactional
    public void deleteDept(Long id) {
        SysDept dept = getById(id);
        if (dept == null) {
            throw new ServiceException("部门不存在");
        }
        if (count(new QueryWrapper<SysDept>().eq("parent_id", id)) > 0) {
            throw new ServiceException("存在下级部门，不能删除");
        }
        if (userMapper.selectCount(new QueryWrapper<SysUser>().eq("dept_id", id)) > 0) {
            throw new ServiceException("该部门下还有用户，不能删除");
        }
        removeById(id);
    }

    private void checkParent(Long parentId) {
        if (parentId != null && parentId != 0 && getById(parentId) == null) {
            throw new ServiceException("上级部门不存在");
        }
    }

    private void apply(SysDept dept, DeptDTO dto) {
        dept.setParentId(dto.getParentId());
        dept.setDeptCode(dto.getDeptCode());
        dept.setDeptName(dto.getDeptName());
        dept.setDeptType(dto.getDeptType() == null ? 1 : dto.getDeptType());
        dept.setLeaderId(dto.getLeaderId());
        dept.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        dept.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        dept.setRemark(dto.getRemark());
    }

    private DeptVO toVO(SysDept dept) {
        DeptVO vo = new DeptVO();
        vo.setId(dept.getId());
        vo.setRecordId(dept.getRecordId());
        vo.setParentId(dept.getParentId());
        vo.setDeptCode(dept.getDeptCode());
        vo.setDeptName(dept.getDeptName());
        vo.setDeptType(dept.getDeptType());
        vo.setLeaderId(dept.getLeaderId());
        vo.setSortOrder(dept.getSortOrder());
        vo.setStatus(dept.getStatus());
        vo.setRemark(dept.getRemark());
        return vo;
    }
}
