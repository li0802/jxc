package com.example.bookshop.controller;

import com.example.bookshop.common.ApiResponse;
import com.example.bookshop.dto.GrnCreateReq;
import com.example.bookshop.entity.*;
import com.example.bookshop.repository.*;
import org.springframework.data.domain.*;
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
        // 1) 头表（不依赖 grn.supplier_id 列）
        Grn grn = new Grn();
        grn = grnTable.save(grn);
        long refId = grn.getId();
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
        data.put("grnNo", String.valueOf(refId));
        return ApiResponse.ok(data);
    }

    @GetMapping("/grns")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Page<Map<String,Object>>> listGrns(@RequestParam(required=false) String keyword,
                                                          @RequestParam(defaultValue="0") int page,
                                                          @RequestParam(defaultValue="20") int size){
        List<Map<String,Object>> rows = new ArrayList<>();
        Page<Grn> pageData = grnTable.findAll(PageRequest.of(0, 1000));
        if (!pageData.isEmpty()){
            for (Grn g : pageData){
                Map<String,Object> m = new HashMap<>();
                m.put("id", g.getId());
                m.put("grnNo", String.valueOf(g.getId()));
                Instant received = ledgerRepo.findByReasonAndRefId("GRN", g.getId()).stream()
                        .map(StockLedger::getEventTime).min(Instant::compareTo).orElse(null);
                m.put("receivedTime", received);
                // 供应商信息通过 grn_receipts 关联
                var header = grnRepo.findById(g.getId()).orElse(null);
                if (header!=null && header.getSupplierId()!=null) {
                    Supplier s = supplierRepo.findById(header.getSupplierId()).orElse(null);
                    if (s!=null) {
                        m.put("vendorName", s.getName());
                        m.put("vendorContact", s.getContact());
                        m.put("vendorPhone", s.getPhone());
                        m.put("vendorEmail", s.getEmail());
                        m.put("vendorTaxNo", s.getTaxNo());
                        m.put("vendorAddress", s.getAddress());
                        m.put("vendorPaymentTerms", s.getPaymentTerms());
                        m.put("vendorActive", s.getActive());
                    }
                } else {
                    m.put("vendorName", null);
                }
                double total = grnItemRepo.findByGrnId(g.getId()).stream()
                        .mapToDouble(it -> Math.abs(Optional.ofNullable(it.getQty()).orElse(0.0)
                                * Optional.ofNullable(it.getUnitCost()).orElse(0.0))).sum();
                m.put("totalCost", total);
                rows.add(m);
            }
        } else {
            // fallback: use ledger grouping when formal grn table empty
            List<StockLedger> all = ledgerRepo.findAll();
            Map<Long, List<StockLedger>> grouped = all.stream()
                    .filter(r -> "GRN".equals(r.getReason()))
                    .collect(Collectors.groupingBy(StockLedger::getRefId));
            for (var e : grouped.entrySet()){
                Long ref = e.getKey();
                var list = e.getValue();
                double total = list.stream().filter(r->Optional.ofNullable(r.getQtyChange()).orElse(0.0)>0)
                        .mapToDouble(r -> Math.abs(r.getQtyChange()*Optional.ofNullable(r.getCost()).orElse(0.0))).sum();
                Instant received = list.stream().map(StockLedger::getEventTime).min(Instant::compareTo).orElse(Instant.now());
                Map<String,Object> m = new HashMap<>();
                m.put("id", ref);
                m.put("grnNo", String.valueOf(ref));
                m.put("receivedTime", received);
                String vendorName = null;
                var header = grnRepo.findById(ref).orElse(null);
                if (header!=null && header.getSupplierId()!=null) {
                    Supplier s = supplierRepo.findById(header.getSupplierId()).orElse(null);
                    if (s!=null) vendorName = s.getName();
                }
                m.put("vendorName", vendorName);
                m.put("totalCost", total);
                rows.add(m);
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
            data.put("grnNo", String.valueOf(headerRow.getId()));
            // 供应商通过 grn_receipts 获取
            grnRepo.findById(id).ifPresent(h -> {
                if (h.getSupplierId()!=null){
                    supplierRepo.findById(h.getSupplierId()).ifPresent(s -> {
                        data.put("vendorName", s.getName());
                        data.put("vendorContact", s.getContact());
                        data.put("vendorPhone", s.getPhone());
                        data.put("vendorEmail", s.getEmail());
                        data.put("vendorTaxNo", s.getTaxNo());
                        data.put("vendorAddress", s.getAddress());
                        data.put("vendorPaymentTerms", s.getPaymentTerms());
                        data.put("vendorActive", s.getActive());
                    });
                }
            });
            List<Map<String,Object>> items = new ArrayList<>();
            for (GrnItem it : grnItemRepo.findByGrnId(headerRow.getId())){
                Map<String,Object> m = new HashMap<>();
                m.put("bookId", it.getBookId());
                m.put("qty", Optional.ofNullable(it.getQty()).orElse(0.0));
                m.put("unitCost", Optional.ofNullable(it.getUnitCost()).orElse(0.0));
                if (it.getBookId()!=null){
                    bookRepo.findById(it.getBookId()).ifPresent(b -> m.put("title", b.getTitle()));
                }
                items.add(m);
            }
            data.put("items", items);
            return ApiResponse.ok(data);
        }
        // fallback to ledger-based detail
        data.put("grnNo", String.valueOf(id));
        List<Map<String,Object>> items = new ArrayList<>();
        for (var r : ledgerRepo.findAll()){
            if ("GRN".equals(r.getReason()) && Objects.equals(r.getRefId(), id)){
                Map<String,Object> it = new HashMap<>();
                it.put("bookId", r.getBookId());
                it.put("qty", Optional.ofNullable(r.getQtyChange()).orElse(0.0));
                it.put("unitCost", Optional.ofNullable(r.getCost()).orElse(0.0));
                items.add(it);
            }
        }
        data.put("items", items);
        return ApiResponse.ok(data);
    }
}
