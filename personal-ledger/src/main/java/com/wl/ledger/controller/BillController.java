package com.wl.ledger.controller;

import com.wl.ledger.common.Result;
import com.wl.ledger.dto.BillDTO;
import com.wl.ledger.dto.BillQuery;
import com.wl.ledger.service.BillService;
import com.wl.ledger.vo.BillVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @GetMapping
    public Result<List<BillVO>> list(BillQuery query) {
        return Result.ok(billService.list(query));
    }

    @PostMapping
    public Result<BillVO> create(@Valid @RequestBody BillDTO dto) {
        return Result.ok(billService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<BillVO> update(@PathVariable Long id, @Valid @RequestBody BillDTO dto) {
        return Result.ok(billService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        billService.delete(id);
        return Result.ok();
    }
}
