package com.example.erp.controller;

import com.example.erp.entity.PurchaseOrder;
import com.example.erp.entity.Supplier;
import com.example.erp.entity.PurchaseOrderItem;
import com.example.erp.entity.SupplierBook;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.example.erp.service.PurchaseOrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchase/orders")
@CrossOrigin
public class PurchaseOrderController {

    private final PurchaseOrderService service;

    public PurchaseOrderController(PurchaseOrderService service) {
        this.service = service;
    }

    @GetMapping
    public Page<PurchaseOrder> list(Pageable pageable){
        return service.list(pageable);
    }

    @GetMapping("/{code}")
    public PurchaseOrder get(@PathVariable String code){
        return service.get(code);
    }

    public static record POItemRequest(Long supplierBookId, String sku, Long bookId, Integer qty, BigDecimal price) {}
    public static record PORequest(String code, Long supplierId, LocalDate receiveDate, BigDecimal totalAmount, String status,
                                   java.util.List<POItemRequest> items) {}

    @PostMapping
    public PurchaseOrder create(@RequestBody PORequest req){
        PurchaseOrder po = new PurchaseOrder();
        po.setCode(req.code());
        if (req.supplierId() != null) {
            Supplier s = new Supplier();
            s.setId(req.supplierId());
            po.setSupplier(s);
        }
        po.setReceiveDate(req.receiveDate());
        po.setTotalAmount(req.totalAmount());
        po.setStatus(req.status());
        if (req.items() != null && !req.items().isEmpty()) {
            java.util.List<PurchaseOrderItem> items = new java.util.ArrayList<>();
            for (POItemRequest ir : req.items()) {
                PurchaseOrderItem it = new PurchaseOrderItem();
                if (ir.supplierBookId() != null) {
                    SupplierBook sb = new SupplierBook();
                    sb.setId(ir.supplierBookId());
                    it.setSupplierBook(sb);
                } else if (ir.bookId() != null) {
                    com.example.erp.entity.Book b = new com.example.erp.entity.Book();
                    b.setId(ir.bookId());
                    it.setBook(b);
                } else if (ir.sku() != null) {
                    com.example.erp.entity.Book b = new com.example.erp.entity.Book();
                    b.setSku(ir.sku());
                    it.setBook(b);
                }
                it.setQty(ir.qty() == null ? 0 : ir.qty());
                it.setPrice(ir.price() == null ? BigDecimal.ZERO : ir.price());
                items.add(it);
            }
            po.setItems(items);
        }
        return service.create(po);
    }

    @PutMapping("/{code}")
    public PurchaseOrder update(@PathVariable String code, @RequestBody PORequest req){
        PurchaseOrder po = new PurchaseOrder();
        po.setCode(code);
        if (req.supplierId() != null) {
            Supplier s = new Supplier();
            s.setId(req.supplierId());
            po.setSupplier(s);
        }
        po.setReceiveDate(req.receiveDate());
        po.setTotalAmount(req.totalAmount());
        po.setStatus(req.status());
        return service.update(code, po);
    }

    @DeleteMapping("/{code}")
    public void delete(@PathVariable String code){
        service.delete(code);
    }

    @PostMapping("/{code}/pay")
    public PurchaseOrder pay(@PathVariable String code){
        return service.pay(code);
    }
}
