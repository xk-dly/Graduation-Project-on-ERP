package com.sistaaa.erp.security;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.mapper.SysDeptMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 数据权限：
 * 1 全部 / 2 本部门 / 3 本部门及以下 / 4 本人 / 5 自定义。
 */
@Component
public class DataScopeHelper {

    private final SysDeptMapper deptMapper;

    public DataScopeHelper(SysDeptMapper deptMapper) {
        this.deptMapper = deptMapper;
    }

    public void apply(QueryWrapper<?> wrapper, LoginUser user, String deptColumn, String creatorColumn) {
        if (user == null || user.getDataScope() == null) {
            return;
        }
        switch (user.getDataScope()) {
            case 1 -> {
                // 全部
            }
            case 2 -> wrapper.eq(deptColumn, user.getDeptId());
            case 3 -> {
                List<Long> deptIds = descendantDeptIds(user.getDeptId());
                if (deptIds.isEmpty()) {
                    wrapper.apply("1 = 0");
                } else {
                    wrapper.in(deptColumn, deptIds);
                }
            }
            case 4 -> wrapper.eq(creatorColumn, user.getUserId());
            case 5 -> {
                Set<Long> custom = user.getCustomDeptIds();
                if (custom == null || custom.isEmpty()) {
                    wrapper.apply("1 = 0");
                } else {
                    wrapper.in(deptColumn, custom);
                }
            }
            default -> {
                // 未知范围，不额外过滤
            }
        }
    }

    public void applyUserScope(QueryWrapper<?> wrapper, LoginUser user) {
        // 用户列表：本人 = 当前用户 id；部门 = sys_user.dept_id
        apply(wrapper, user, "dept_id", "id");
    }

    public List<Long> descendantDeptIds(Long rootId) {
        if (rootId == null) {
            return List.of();
        }
        List<SysDept> all = deptMapper.selectList(null);
        Map<Long, List<Long>> children = new HashMap<>();
        for (SysDept dept : all) {
            Long parent = dept.getParentId() == null ? 0L : dept.getParentId();
            children.computeIfAbsent(parent, k -> new ArrayList<>()).add(dept.getId());
        }
        List<Long> result = new ArrayList<>();
        Set<Long> visited = new HashSet<>();
        ArrayDeque<Long> queue = new ArrayDeque<>();
        queue.add(rootId);
        while (!queue.isEmpty()) {
            Long current = queue.poll();
            if (!visited.add(current)) {
                continue;
            }
            result.add(current);
            List<Long> childIds = children.get(current);
            if (childIds != null) {
                queue.addAll(childIds);
            }
        }
        return result;
    }
}
