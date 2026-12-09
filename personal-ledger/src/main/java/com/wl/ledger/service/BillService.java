package com.wl.ledger.service;

import com.wl.ledger.dto.BillDTO;
import com.wl.ledger.dto.BillQuery;
import com.wl.ledger.vo.BillVO;
import com.wl.ledger.vo.StatsVO;

import java.util.List;

public interface BillService {

    List<BillVO> list(BillQuery query);

    BillVO create(BillDTO dto);

    BillVO update(Long id, BillDTO dto);

    void delete(Long id);

    StatsVO stats(String month);
}
