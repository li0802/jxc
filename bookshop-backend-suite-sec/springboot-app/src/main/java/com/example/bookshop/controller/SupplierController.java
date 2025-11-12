package com.example.bookshop.controller;

import com.example.bookshop.common.ApiResponse;
import com.example.bookshop.entity.Supplier;
import com.example.bookshop.repository.SupplierRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class SupplierController {
    private final SupplierRepository repo;
    public SupplierController(SupplierRepository repo){this.repo=repo;}

    @GetMapping("/suppliers")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<List<Supplier>> list(@RequestParam(value = "name", required = false) String name){
        List<Supplier> list = repo.findAll();
        if (name!=null && !name.isBlank()){
            String k = name.toLowerCase();
            list = list.stream().filter(s -> s.getName()!=null && s.getName().toLowerCase().contains(k)).collect(Collectors.toList());
        }
        return ApiResponse.ok(list);
    }
}

