package com.example.erp.controller;

import com.example.erp.entity.*;
import com.example.erp.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        YearMonth ym = YearMonth.from(today);

        // 本月采购额：根据采购订单收货日期统计
        BigDecimal purchaseMonthly = poRepo.findAll().stream()
                .filter(po -> po.getReceiveDate() != null && YearMonth.from(po.getReceiveDate()).equals(ym))
                .map(PurchaseOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 本月销售额 / 今日销售额 / 昨日销售额：根据销售订单创建时间统计（仅完成的订单）
        List<SalesOrder> sales = soRepo.findAll();
        BigDecimal salesMonthly = sales.stream()
                .filter(so -> so.getCreatedAt() != null
                        && "完成".equals(so.getStatus())
                        && YearMonth.from(so.getCreatedAt()).equals(ym))
                .map(SalesOrder::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal todaySales = sales.stream()
                .filter(so -> so.getCreatedAt() != null
                        && "完成".equals(so.getStatus())
                        && so.getCreatedAt().toLocalDate().equals(today))
                .map(SalesOrder::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal yesterdaySales = sales.stream()
                .filter(so -> so.getCreatedAt() != null
                        && "完成".equals(so.getStatus())
                        && so.getCreatedAt().toLocalDate().equals(yesterday))
                .map(SalesOrder::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 销售日环比（与昨日相比），避免除以 0
        BigDecimal salesDayRate = BigDecimal.ZERO;
        if (yesterdaySales.compareTo(BigDecimal.ZERO) > 0) {
            salesDayRate = todaySales.subtract(yesterdaySales)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(yesterdaySales, 1, BigDecimal.ROUND_HALF_UP);
        }

        // 库存总值：所有在售图书 price * stock
        BigDecimal inventoryValue = bookRepo.findAll().stream()
                .filter(Book::isEnabled)
                .map(b -> b.getPrice().multiply(BigDecimal.valueOf(b.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 未收/未付合计：未收款 AR + 未付款 AP
        BigDecimal arUnpaid = arRepo.findAll().stream()
                .filter(ar -> "未收款".equals(ar.getStatus()))
                .map(ArRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal apUnpaid = apRepo.findAll().stream()
                .filter(ap -> "未付款".equals(ap.getStatus()))
                .map(ApRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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

        List<PurchaseOrder> purchaseOrders = poRepo.findAll();
        List<SalesOrder> salesOrders = soRepo.findAll();

        List<String> labels = months.stream()
                .map(m -> m.getMonthValue() + "月")
                .collect(Collectors.toList());

        List<BigDecimal> purchaseSeries = new ArrayList<>();
        List<BigDecimal> salesSeries = new ArrayList<>();

        for (YearMonth m : months) {
            BigDecimal p = purchaseOrders.stream()
                    .filter(po -> po.getReceiveDate() != null && YearMonth.from(po.getReceiveDate()).equals(m))
                    .map(PurchaseOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            purchaseSeries.add(p);

            BigDecimal s = salesOrders.stream()
                    .filter(so -> so.getCreatedAt() != null
                            && "完成".equals(so.getStatus())
                            && YearMonth.from(so.getCreatedAt()).equals(m))
                    .map(SalesOrder::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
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
        List<SalesOrder> orders = soRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return orders.stream()
                .filter(o -> o.getCreatedAt() != null)
                .limit(30)
                .map(o -> Map.<String, Object>of(
                        "time", o.getCreatedAt(),
                        "type", "销售订单",
                        "code", o.getCode(),
                        "amount", o.getAmount()
                ))
                .collect(Collectors.toList());
    }
}
