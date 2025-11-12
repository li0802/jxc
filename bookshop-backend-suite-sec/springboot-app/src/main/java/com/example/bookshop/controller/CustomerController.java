package com.example.bookshop.controller;

import com.example.bookshop.common.ApiResponse;
import com.example.bookshop.entity.Customer;
import com.example.bookshop.repository.CustomerRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class CustomerController {
    private final CustomerRepository repo;

    public CustomerController(CustomerRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/customers")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<List<Customer>> list(@RequestParam(value = "name", required = false) String name) {
        List<Customer> list = repo.findAll();
        if (name != null && !name.isBlank()) {
            String k = name.toLowerCase();
            list = list.stream().filter(c -> c.getName() != null && c.getName().toLowerCase().contains(k)).collect(Collectors.toList());
        }
        return ApiResponse.ok(list);
    }
}
