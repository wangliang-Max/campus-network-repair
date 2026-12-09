package com.wl.ledger.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BillDTO {

    @NotBlank(message = "类型不能为空")
    private String type;

    @NotNull(message = "请选择分类")
    private Long categoryId;

    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    private BigDecimal amount;

    @NotNull(message = "日期不能为空")
    private LocalDate billDate;

    @Size(max = 200, message = "备注最长 200 个字符")
    private String remark;
}
