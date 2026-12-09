package com.wl.ledger.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wl.ledger.entity.Bill;
import com.wl.ledger.vo.BillVO;
import com.wl.ledger.vo.CategoryStatVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface BillMapper extends BaseMapper<Bill> {

    List<BillVO> selectVOByUser(@Param("userId") Long userId,
                                @Param("start") LocalDate start,
                                @Param("end") LocalDate end,
                                @Param("type") String type,
                                @Param("categoryId") Long categoryId);

    BigDecimal sumByType(@Param("userId") Long userId,
                         @Param("start") LocalDate start,
                         @Param("end") LocalDate end,
                         @Param("type") String type);

    List<CategoryStatVO> sumExpenseByCategory(@Param("userId") Long userId,
                                              @Param("start") LocalDate start,
                                              @Param("end") LocalDate end);
}
