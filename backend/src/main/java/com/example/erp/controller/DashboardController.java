package com.example.erp.controller;

import com.example.erp.entity.*;
import com.example.erp.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin
public class DashboardController {

    private final PurchaseOrderRepository poRepo;
    private final SalesOrderRepository soRepo;
    private final BookRepository bookRepo;
    private final ArRecordRepository arRepo;
    private final ApRecordRepository apRepo;

    public DashboardController(PurchaseOrderRepository poRepo,
                               SalesOrderRepository soRepo,
                               BookRepository bookRepo,
                               ArRecordRepository arRepo,
                               ApRecordRepository apRepo) {
        this.poRepo = poRepo;
        this.soRepo = soRepo;
        this.bookRepo = bookRepo;
        this.arRepo = arRepo;
        this.apRepo = apRepo;
    }

    private BigDecimal zeroIfNull(BigDecimal val) {
        return val == null ? BigDecimal.ZERO : val;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        YearMonth ym = YearMonth.from(today);

        // 本月采购额
        BigDecimal purchaseMonthly = zeroIfNull(poRepo.sumTotalAmountByReceiveDateBetween(ym.atDay(1), ym.atEndOfMonth()));

        // 本月销售额
        BigDecimal salesMonthly = zeroIfNull(soRepo.sumAmountByStatusAndCreatedAtBetween(
                "完成", ym.atDay(1).atStartOfDay(), ym.atEndOfMonth().atTime(LocalTime.MAX)));

        // 今日销售额
        BigDecimal todaySales = zeroIfNull(soRepo.sumAmountByStatusAndCreatedAtBetween(
                "完成", today.atStartOfDay(), today.atTime(LocalTime.MAX)));

        // 昨日销售额
        BigDecimal yesterdaySales = zeroIfNull(soRepo.sumAmountByStatusAndCreatedAtBetween(
                "完成", yesterday.atStartOfDay(), yesterday.atTime(LocalTime.MAX)));

        // 销售日环比
        BigDecimal salesDayRate = BigDecimal.ZERO;
        if (yesterdaySales.compareTo(BigDecimal.ZERO) > 0) {
            salesDayRate = todaySales.subtract(yesterdaySales)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(yesterdaySales, 1, BigDecimal.ROUND_HALF_UP);
        }

        // 库存总值
        BigDecimal inventoryValue = zeroIfNull(bookRepo.sumInventoryValue());

        // 未收/未付合计
        BigDecimal arUnpaid = zeroIfNull(arRepo.sumAmountByStatus("未收款"));
        BigDecimal apUnpaid = zeroIfNull(apRepo.sumAmountByStatus("未付款"));
        BigDecimal arap = arUnpaid.add(apUnpaid);

        Map<String, Object> result = new HashMap<>();
        result.put("purchaseMonthly", purchaseMonthly);
        result.put("salesMonthly", salesMonthly);
        result.put("inventoryValue", inventoryValue);
        result.put("arap", arap);
        result.put("todaySales", todaySales);
        result.put("salesDayRate", salesDayRate);
        return result;
    }

    /**
     * 最近 6 个月采购/销售趋势（用于折线图）
     */
    @GetMapping("/trend")
    public Map<String, Object> trend() {
        LocalDate now = LocalDate.now();
        List<YearMonth> months = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            months.add(YearMonth.from(now).minusMonths(i));
        }

        List<String> labels = new ArrayList<>();
        List<BigDecimal> purchaseSeries = new ArrayList<>();
        List<BigDecimal> salesSeries = new ArrayList<>();

        for (YearMonth m : months) {
            labels.add(m.getMonthValue() + "月");

            BigDecimal p = zeroIfNull(poRepo.sumTotalAmountByReceiveDateBetween(m.atDay(1), m.atEndOfMonth()));
            purchaseSeries.add(p);

            BigDecimal s = zeroIfNull(soRepo.sumAmountByStatusAndCreatedAtBetween(
                    "完成", m.atDay(1).atStartOfDay(), m.atEndOfMonth().atTime(LocalTime.MAX)));
            salesSeries.add(s);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("purchase", purchaseSeries);
        result.put("sales", salesSeries);
        return result;
    }

    /**
     * 最近交易列表：按时间倒序返回最近若干笔销售订单
     */
    @GetMapping("/recent-transactions")
    public List<Map<String, Object>> recentTransactions() {
        // 使用分页查询，只取前 30 条
        List<SalesOrder> orders = soRepo.findAll(
                PageRequest.of(0, 30, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).getContent();

        return orders.stream()
                .map(o -> Map.<String, Object>of(
                        "time", o.getCreatedAt() != null ? o.getCreatedAt() : LocalDateTime.now(),
                        "type", "销售订单",
                        "code", o.getCode(),
                        "amount", o.getAmount()
                ))
                .collect(Collectors.toList());
    }
}
