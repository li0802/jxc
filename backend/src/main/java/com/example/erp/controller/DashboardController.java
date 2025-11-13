package com.example.erp.controller;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin
public class DashboardController {

    @GetMapping("/stats")
    public Map<String, Object> stats(){
        // 简单示例，真实项目应统计数据库数据
        return Map.of(
                "purchaseMonthly", new BigDecimal("12800.50"),
                "salesMonthly", new BigDecimal("18600.75"),
                "inventoryValue", new BigDecimal("52300.20"),
                "arap", new BigDecimal("9400.00")
        );
    }
}
