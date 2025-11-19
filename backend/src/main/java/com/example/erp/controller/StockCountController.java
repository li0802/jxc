package com.example.erp.controller;

import com.example.erp.entity.StockCount;
import com.example.erp.entity.StockCountItem;
import com.example.erp.repository.StockCountSummary;
import com.example.erp.service.StockCountService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-counts")
@CrossOrigin
public class StockCountController {

    private final StockCountService service;

    public StockCountController(StockCountService service) {
        this.service = service;
    }

    public record CreateRequest(String note) {}
    public record UpdateItemRequest(Integer countedQty) {}

    @GetMapping
    public List<StockCountSummary> list(@RequestParam(value = "status", required = false) String status) {
        return service.list(status);
    }

    @GetMapping("/{code}")
    public StockCount get(@PathVariable String code) {
        return service.get(code);
    }

    @PostMapping
    public StockCount create(@RequestBody(required = false) CreateRequest req, Authentication authentication) {
        String note = req == null ? null : req.note();
        String username = authentication != null ? authentication.getName() : null;
        return service.start(note, username);
    }

    @PutMapping("/items/{id}")
    public StockCountItem updateItem(@PathVariable Long id, @RequestBody UpdateItemRequest req) {
        int qty = req.countedQty() == null ? 0 : req.countedQty();
        return service.updateItemQty(id, qty);
    }

    @PostMapping("/{code}/confirm")
    public StockCount confirm(@PathVariable String code, Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        return service.confirm(code, username);
    }
}

