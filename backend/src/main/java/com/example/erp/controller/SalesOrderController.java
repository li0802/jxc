package com.example.erp.controller;

import com.example.erp.entity.SalesOrder;
import com.example.erp.service.SalesOrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales/orders")
@CrossOrigin
public class SalesOrderController {

    private final SalesOrderService service;

    public SalesOrderController(SalesOrderService service) {
        this.service = service;
    }

    @GetMapping
    public Page<SalesOrder> list(Pageable pageable){
        return service.list(pageable);
    }

    @GetMapping("/{code}")
    public SalesOrder get(@PathVariable String code){
        return service.get(code);
    }

    @PostMapping
    public SalesOrder create(@RequestBody SalesOrder order){
        return service.createOrUpdate(order);
    }

    @PutMapping("/{code}")
    public SalesOrder update(@PathVariable String code, @RequestBody SalesOrder order){
        order.setCode(code);
        return service.createOrUpdate(order);
    }

    @PostMapping("/{code}/refund")
    public SalesOrder refund(@PathVariable String code, Authentication authentication){
        String username = authentication != null ? authentication.getName() : null;
        return service.refund(code, username);
    }

    @DeleteMapping("/{code}")
    public void delete(@PathVariable String code){
        service.delete(code);
    }
}
