package com.sistaaa.erp.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_user_dept_scope")
public class SysUserDeptScope {
    private Long userId;
    private Long deptId;
}
