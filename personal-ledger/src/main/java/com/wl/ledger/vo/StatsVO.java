package com.wl.ledger.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class StatsVO {

    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal balance;
    private List<CategoryStatVO> categories;
}
