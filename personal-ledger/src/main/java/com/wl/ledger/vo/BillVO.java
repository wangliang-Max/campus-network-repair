package com.wl.ledger.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BillVO {

    private Long id;
    private String type;
    private Long categoryId;
    private String categoryName;
    private BigDecimal amount;
    private LocalDate billDate;
    private String remark;
}
