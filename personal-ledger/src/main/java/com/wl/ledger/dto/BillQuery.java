package com.wl.ledger.dto;

import lombok.Data;

@Data
public class BillQuery {

    private String month;
    private String type;
    private Long categoryId;
}
