package com.example.erp.service;

import com.example.erp.entity.Supplier;
import com.example.erp.entity.SupplierBook;
import com.example.erp.repository.SupplierBookRepository;
import com.example.erp.repository.SupplierRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository repo;
    private final SupplierBookRepository supplierBookRepo;

    public SupplierService(SupplierRepository repo, SupplierBookRepository supplierBookRepo) {
        this.repo = repo;
        this.supplierBookRepo = supplierBookRepo;
    }

    public Page<Supplier> list(Pageable pageable){
        return repo.findAll(pageable);
    }

    public Supplier get(Long id){
        return repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Supplier not found"));
    }

    public Supplier save(Supplier s){
        return repo.save(s);
    }

    public void delete(Long id){
        repo.deleteById(id);
    }

    public List<Supplier> all(){
        return repo.findAll();
    }

    public List<SupplierBook> catalog(Long supplierId) {
        return supplierBookRepo.findBySupplier_Id(supplierId);
    }
}
