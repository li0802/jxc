package com.example.erp.controller;

import com.example.erp.entity.Supplier;
import com.example.erp.entity.SupplierBook;
import com.example.erp.service.SupplierService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin
public class SupplierController {

    private final SupplierService service;

    public SupplierController(SupplierService service) {
        this.service = service;
    }

    @GetMapping
    public Page<Supplier> list(Pageable pageable){
        return service.list(pageable);
    }

    @GetMapping("/all")
    public List<Supplier> all(){
        return service.all();
    }

    @GetMapping("/{id}")
    public Supplier get(@PathVariable Long id){
        return service.get(id);
    }

    @GetMapping("/{id}/catalog")
    public java.util.List<SupplierBook> catalog(@PathVariable Long id){
        return service.catalog(id);
    }

    @PostMapping
    public Supplier save(@RequestBody Supplier s){
        return service.save(s);
    }

    @PutMapping("/{id}")
    public Supplier update(@PathVariable Long id, @RequestBody Supplier s){
        s.setId(id);
        return service.save(s);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        service.delete(id);
    }
}
