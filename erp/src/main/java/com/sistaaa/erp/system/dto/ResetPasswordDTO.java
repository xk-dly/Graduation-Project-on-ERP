package com.sistaaa.erp.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordDTO {
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 64, message = "新密码长度 6-64")
    private String newPassword;
}
