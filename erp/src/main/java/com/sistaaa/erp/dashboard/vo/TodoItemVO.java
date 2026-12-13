package com.sistaaa.erp.dashboard.vo;

import lombok.Data;

@Data
public class TodoItemVO {
    private String code;
    private String label;
    private long count;
    private String path;
    private String query;
    private String permission;
}
