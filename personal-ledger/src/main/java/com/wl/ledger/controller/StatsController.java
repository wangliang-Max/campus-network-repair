package com.wl.ledger.controller;

import com.wl.ledger.common.Result;
import com.wl.ledger.service.BillService;
import com.wl.ledger.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final BillService billService;

    @GetMapping
    public Result<StatsVO> stats(@RequestParam(required = false) String month) {
        return Result.ok(billService.stats(month));
    }
}
