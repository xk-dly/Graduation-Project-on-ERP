package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.util.List;

@Data
public class ImportResultVO {
    private String batchNo;
    private int total;
    private int success;
    private int fail;
    private List<String> errors;
}
