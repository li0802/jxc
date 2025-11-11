package com.example.bookshop.controller;

import com.example.bookshop.repository.StockLedgerRepository;
import com.example.bookshop.entity.StockLedger;
import com.example.bookshop.common.ApiResponse;
import org.apache.commons.csv.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final StockLedgerRepository ledgerRepo;
    public ReportController(StockLedgerRepository l){ this.ledgerRepo=l; }

    @GetMapping("/ledger")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Page<StockLedger>> ledger(
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) Long refId,
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            Pageable pageable){

        Specification<StockLedger> spec = (root, query, cb) -> {
            var p = cb.conjunction();
            if (reason != null && !reason.isBlank()) {
                p.getExpressions().add(cb.equal(root.get("reason"), reason));
            }
            if (refId != null) {
                p.getExpressions().add(cb.equal(root.get("refId"), refId));
            }
            if (locationId != null) {
                p.getExpressions().add(cb.equal(root.get("locationId"), locationId));
            }
            if (from != null && to != null) {
                try {
                    Instant f = Instant.parse(from + (from.length()==10?"T00:00:00Z":""));
                    Instant t = Instant.parse(to + (to.length()==10?"T23:59:59Z":""));
                    p.getExpressions().add(cb.between(root.get("eventTime"), f, t));
                } catch (Exception ignored) {}
            }
            return p;
        };

        return ApiResponse.ok(ledgerRepo.findAll(spec, pageable));
    }

    @GetMapping("/ledger/export")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportLedger(@RequestParam(defaultValue="csv") String format, HttpServletResponse resp) throws IOException {
        Page<StockLedger> page = ledgerRepo.findAll(PageRequest.of(0, 10000));
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/csv");
        resp.setHeader("Content-Disposition","attachment; filename=stock_ledger.csv");
        try (var writer = new OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8)) {
            CSVPrinter csv = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("id","eventTime","bookId","locationId","qtyChange","cost","reason","refType","refId"));
            for (var r : page.getContent()){
                csv.printRecord(r.getId(), r.getEventTime(), r.getBookId(), r.getLocationId(), r.getQtyChange(), r.getCost(), r.getReason(), r.getRefType(), r.getRefId());
            }
            csv.flush();
        }
    }
}
