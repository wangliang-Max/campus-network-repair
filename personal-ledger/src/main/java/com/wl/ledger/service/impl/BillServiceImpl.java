package com.wl.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wl.ledger.common.BizException;
import com.wl.ledger.dto.BillDTO;
import com.wl.ledger.dto.BillQuery;
import com.wl.ledger.entity.Bill;
import com.wl.ledger.entity.Category;
import com.wl.ledger.mapper.BillMapper;
import com.wl.ledger.mapper.CategoryMapper;
import com.wl.ledger.security.UserContext;
import com.wl.ledger.service.BillService;
import com.wl.ledger.vo.BillVO;
import com.wl.ledger.vo.CategoryStatVO;
import com.wl.ledger.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final BillMapper billMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public List<BillVO> list(BillQuery query) {
        YearMonth month = parseMonth(query.getMonth());
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        String type = StringUtils.hasText(query.getType()) ? query.getType().toUpperCase() : null;
        return billMapper.selectVOByUser(UserContext.userId(), start, end, type, query.getCategoryId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BillVO create(BillDTO dto) {
        Category category = requireCategory(dto.getCategoryId(), dto.getType());
        Bill bill = new Bill();
        bill.setUserId(UserContext.userId());
        apply(bill, dto, category);
        bill.setCreatedAt(LocalDateTime.now());
        billMapper.insert(bill);
        return toVO(bill, category.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BillVO update(Long id, BillDTO dto) {
        Bill bill = requireOwned(id);
        Category category = requireCategory(dto.getCategoryId(), dto.getType());
        apply(bill, dto, category);
        billMapper.updateById(bill);
        return toVO(bill, category.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requireOwned(id);
        billMapper.deleteById(id);
    }

    @Override
    public StatsVO stats(String monthText) {
        YearMonth month = parseMonth(monthText);
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        Long userId = UserContext.userId();

        BigDecimal income = zeroIfNull(billMapper.sumByType(userId, start, end, "INCOME"));
        BigDecimal expense = zeroIfNull(billMapper.sumByType(userId, start, end, "EXPENSE"));
        List<CategoryStatVO> categories = billMapper.sumExpenseByCategory(userId, start, end);

        StatsVO vo = new StatsVO();
        vo.setIncome(income);
        vo.setExpense(expense);
        vo.setBalance(income.subtract(expense));
        vo.setCategories(categories);
        return vo;
    }

    private void apply(Bill bill, BillDTO dto, Category category) {
        bill.setType(category.getType());
        bill.setCategoryId(category.getId());
        bill.setAmount(dto.getAmount());
        bill.setBillDate(dto.getBillDate());
        bill.setRemark(dto.getRemark());
        bill.setUpdatedAt(LocalDateTime.now());
    }

    private Category requireCategory(Long categoryId, String type) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException(404, "分类不存在");
        }
        if (!category.getType().equalsIgnoreCase(type)) {
            throw new BizException(400, "分类与收支类型不匹配");
        }
        return category;
    }

    private Bill requireOwned(Long id) {
        Bill bill = billMapper.selectById(id);
        if (bill == null || !bill.getUserId().equals(UserContext.userId())) {
            throw new BizException(404, "记录不存在");
        }
        return bill;
    }

    private BillVO toVO(Bill bill, String categoryName) {
        BillVO vo = new BillVO();
        vo.setId(bill.getId());
        vo.setType(bill.getType());
        vo.setCategoryId(bill.getCategoryId());
        vo.setCategoryName(categoryName);
        vo.setAmount(bill.getAmount());
        vo.setBillDate(bill.getBillDate());
        vo.setRemark(bill.getRemark());
        return vo;
    }

    private YearMonth parseMonth(String monthText) {
        if (!StringUtils.hasText(monthText)) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(monthText);
        } catch (Exception e) {
            throw new BizException(400, "月份格式应为 yyyy-MM");
        }
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
