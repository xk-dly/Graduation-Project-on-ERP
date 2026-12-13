package com.sistaaa.erp.masterdata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("import_batches")
public class ImportBatch {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String recordId;
    private String batchNo;
    private String module;
    private String fileName;
    private String templateType;
    private Integer totalRows;
    private Integer successRows;
    private Integer failRows;
    private Integer status;
    private String errorDetail;
    private Long operatorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
