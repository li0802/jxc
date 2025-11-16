package com.example.erp.controller;

import com.example.erp.entity.ApRecord;
import com.example.erp.repository.ApRecordRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/finance/ap")
@CrossOrigin
public class ApController {

    private final ApRecordRepository repo;

    public ApController(ApRecordRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Page<ApRecord> list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate to,
            Pageable pageable){
        Specification<ApRecord> spec = (root, cq, cb) -> {
            java.util.List<jakarta.persistence.criteria.Predicate> ps = new java.util.ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                ps.add(cb.like(root.get("purchaseOrderCode"), "%" + keyword + "%"));
            }
            if (status != null && !status.isBlank()) {
                ps.add(cb.equal(root.get("status"), status));
            }
            if (from != null) {
                ps.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from.atStartOfDay()));
            }
            if (to != null) {
                ps.add(cb.lessThanOrEqualTo(root.get("createdAt"), to.atTime(23,59,59)));
            }
            return cb.and(ps.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        // 默认按日期倒序
        org.springframework.data.domain.Sort sort = pageable.getSort().isSorted()
                ? pageable.getSort()
                : org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt");
        Pageable sorted = org.springframework.data.domain.PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        return repo.findAll(spec, sorted);
    }

    @PostMapping("/{id}/pay")
    public ApRecord markPaid(@PathVariable Long id){
        ApRecord ap = repo.findById(id).orElseThrow();
        ap.setStatus("已付款");
        ap.setPaidAt(LocalDateTime.now());
        return repo.save(ap);
    }
}
