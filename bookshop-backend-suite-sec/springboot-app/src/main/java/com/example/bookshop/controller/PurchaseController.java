package com.example.bookshop.controller;

import com.example.bookshop.common.ApiResponse;
import com.example.bookshop.dto.GrnCreateReq;
import com.example.bookshop.entity.*;
import com.example.bookshop.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/purchase")
public class PurchaseController {
    private final StockLedgerRepository ledgerRepo;
    private final GrnReceiptRepository grnRepo; // legacy header for fallback
    private final GrnRepository grnTable;
    private final GrnItemRepository grnItemRepo;
    private final SupplierRepository supplierRepo;
    private final BookRepository bookRepo;

    public PurchaseController(StockLedgerRepository repo, GrnReceiptRepository grnRepo, SupplierRepository supplierRepo,
                              GrnRepository grnTable, GrnItemRepository grnItemRepo, BookRepository bookRepo){
        this.ledgerRepo = repo; this.grnRepo = grnRepo; this.supplierRepo = supplierRepo; this.grnTable = grnTable; this.grnItemRepo = grnItemRepo; this.bookRepo = bookRepo;
    }

    @PostMapping("/grn")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> createGrn(@RequestBody GrnCreateReq req){
        Instant now = Instant.now();
        // 1) 头表（兼容仅存在最小字段的数据库）
        Grn grn = new Grn();
        grn.setPoId(req.getPoId());
        grn.setLocationId(req.getLocationId());
        grn.setReceivedAt(now);
        grn = grnTable.save(grn);
        long refId = grn.getId();
        if (grn.getGrnNo()==null || grn.getGrnNo().isBlank()) {
            grn.setGrnNo(String.valueOf(refId));
            grnTable.save(grn);
        }
        // 1.1) 兼容头信息：记录到 grn_receipts 表以关联供应商与收货时间
        GrnReceipt header = new GrnReceipt();
        header.setId(refId);
        header.setSupplierId(req.getSupplierId());
        header.setReceivedTime(now);
        grnRepo.save(header);
        // 2) 明细 + 台账
        if (req.getItems()!=null){
            for (var it : req.getItems()){
                GrnItem gi = new GrnItem();
                gi.setGrnId(refId);
                gi.setBookId(it.getBookId());
                gi.setQty(Math.abs(Optional.ofNullable(it.getQty()).orElse(0.0)));
                gi.setUnitCost(Optional.ofNullable(it.getUnitCost()).orElse(0.0));
                grnItemRepo.save(gi);

                StockLedger r = new StockLedger();
                r.setEventTime(now);
                r.setBookId(it.getBookId());
                r.setLocationId(req.getLocationId());
                r.setQtyChange(Math.abs(Optional.ofNullable(it.getQty()).orElse(0.0)));
                r.setCost(Optional.ofNullable(it.getUnitCost()).orElse(0.0));
                r.setReason("GRN");
                r.setRefType("GRN");
                r.setRefId(refId);
                ledgerRepo.save(r);
            }
        }
        Map<String,Object> data = new HashMap<>();
        data.put("id", refId);
        data.put("grnNo", Optional.ofNullable(grn.getGrnNo()).orElse(String.valueOf(refId)));
        return ApiResponse.ok(data);
    }

    @GetMapping("/grns")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Page<Map<String,Object>>> listGrns(@RequestParam(required=false) String keyword,
                                                          @RequestParam(defaultValue="0") int page,
                                                          @RequestParam(defaultValue="20") int size){
        List<Map<String,Object>> rows = new ArrayList<>();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Grn> pageData = grnTable.findAll(pageable);
        if (!pageData.isEmpty()){
            for (Grn g : pageData){
                rows.add(buildGrnRow(g));
            }
        } else {
            // fallback: use ledger grouping when formal grn表缺失
            List<StockLedger> all = ledgerRepo.findAll();
            Map<Long, List<StockLedger>> grouped = all.stream()
                    .filter(r -> "GRN".equals(r.getReason()))
                    .collect(Collectors.groupingBy(StockLedger::getRefId));
            for (var e : grouped.entrySet()){
                rows.add(buildLedgerFallbackRow(e.getKey(), e.getValue()));
            }
        }
        if (keyword!=null && !keyword.isBlank()){
            String k = keyword.toLowerCase();
            rows = rows.stream().filter(r -> String.valueOf(r.get("grnNo")).toLowerCase().contains(k)
                    || String.valueOf(r.getOrDefault("vendorName","-")).toLowerCase().contains(k)).collect(Collectors.toList());
        }
        int from = Math.max(0, page*size);
        int to = Math.min(rows.size(), from+size);
        List<Map<String,Object>> content = from>=to? List.of(): rows.subList(from,to);
        Page<Map<String,Object>> result = new PageImpl<>(content, PageRequest.of(page,size), rows.size());
        return ApiResponse.ok(result);
    }

    @GetMapping("/grns/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Map<String,Object>> grnDetail(@PathVariable("id") Long id){
        Map<String,Object> data = new HashMap<>();
        var headerRow = grnTable.findById(id).orElse(null);
        if (headerRow!=null){
            data.put("id", headerRow.getId());
            data.put("grnNo", Optional.ofNullable(headerRow.getGrnNo()).orElse(String.valueOf(headerRow.getId())));
            data.put("poId", headerRow.getPoId());
            data.put("locationId", headerRow.getLocationId());
            data.put("receivedTime", headerRow.getReceivedAt());
            enrichVendorInfo(data, id);
            List<Map<String,Object>> items = new ArrayList<>();
            double total = 0;
            for (GrnItem it : grnItemRepo.findByGrnId(headerRow.getId())){
                Map<String,Object> m = new HashMap<>();
                m.put("bookId", it.getBookId());
                m.put("qty", Optional.ofNullable(it.getQty()).orElse(0.0));
                double unitCost = Optional.ofNullable(it.getUnitCost()).orElse(0.0);
                m.put("unitCost", unitCost);
                if (it.getBookId()!=null){
                    bookRepo.findById(it.getBookId()).ifPresent(b -> m.put("title", b.getTitle()));
                }
                total += Optional.ofNullable(it.getQty()).orElse(0.0) * unitCost;
                items.add(m);
            }
            data.put("items", items);
            data.put("totalCost", total);
            return ApiResponse.ok(data);
        }
        // fallback to ledger-based detail
        data.put("grnNo", String.valueOf(id));
        enrichVendorInfo(data, id);
        List<Map<String,Object>> items = new ArrayList<>();
        double total = 0;
        for (var r : ledgerRepo.findAll()){
            if ("GRN".equals(r.getReason()) && Objects.equals(r.getRefId(), id)){
                Map<String,Object> it = new HashMap<>();
                it.put("bookId", r.getBookId());
                double qty = Optional.ofNullable(r.getQtyChange()).orElse(0.0);
                double unitCost = Optional.ofNullable(r.getCost()).orElse(0.0);
                it.put("qty", qty);
                it.put("unitCost", unitCost);
                total += qty * unitCost;
                items.add(it);
            }
        }
        data.put("items", items);
        data.put("totalCost", total);
        return ApiResponse.ok(data);
    }

    private Map<String,Object> buildGrnRow(Grn g){
        Map<String,Object> m = new HashMap<>();
        m.put("id", g.getId());
        m.put("grnNo", Optional.ofNullable(g.getGrnNo()).orElse(String.valueOf(g.getId())));
        m.put("poId", g.getPoId());
        m.put("locationId", g.getLocationId());
        m.put("receivedTime", Optional.ofNullable(g.getReceivedAt()).orElseGet(() ->
                ledgerRepo.findByReasonAndRefId("GRN", g.getId()).stream()
                        .map(StockLedger::getEventTime).min(Instant::compareTo).orElse(null)));
        enrichVendorInfo(m, g.getId());
        double total = grnItemRepo.findByGrnId(g.getId()).stream()
                .mapToDouble(it -> Math.abs(Optional.ofNullable(it.getQty()).orElse(0.0)
                        * Optional.ofNullable(it.getUnitCost()).orElse(0.0))).sum();
        m.put("totalCost", total);
        m.putIfAbsent("vendorName", "-");
        return m;
    }

    private Map<String,Object> buildLedgerFallbackRow(Long ref, List<StockLedger> list){
        Map<String,Object> m = new HashMap<>();
        m.put("id", ref);
        m.put("grnNo", String.valueOf(ref));
        m.put("receivedTime", list.stream().map(StockLedger::getEventTime).min(Instant::compareTo).orElse(null));
        enrichVendorInfo(m, ref);
        double total = list.stream().filter(r->Optional.ofNullable(r.getQtyChange()).orElse(0.0)>0)
                .mapToDouble(r -> Math.abs(r.getQtyChange()*Optional.ofNullable(r.getCost()).orElse(0.0))).sum();
        m.put("totalCost", total);
        m.putIfAbsent("vendorName", "-");
        return m;
    }

    private void enrichVendorInfo(Map<String,Object> target, Long refId){
        grnRepo.findById(refId).ifPresent(h -> {
            if (h.getSupplierId()!=null){
                supplierRepo.findById(h.getSupplierId()).ifPresent(s -> {
                    target.put("vendorId", s.getId());
                    target.put("vendorName", s.getName());
                    target.put("vendorContact", s.getContact());
                    target.put("vendorPhone", s.getPhone());
                    target.put("vendorEmail", s.getEmail());
                    target.put("vendorTaxNo", s.getTaxNo());
                    target.put("vendorAddress", s.getAddress());
                    target.put("vendorPaymentTerms", s.getPaymentTerms());
                    target.put("vendorActive", s.getActive());
                });
            }
        });
        target.putIfAbsent("vendorName", "-");
    }
}
