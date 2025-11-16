package com.example.erp.controller;

import com.example.erp.entity.Supplier;
import com.example.erp.entity.PurchaseOrder;
import com.example.erp.repository.PurchaseOrderRepository;
import com.example.erp.repository.BookRepository;
import com.example.erp.repository.SupplierRepository;
import com.opencsv.CSVWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/import-export")
@CrossOrigin
public class ImportExportController {

    private final SupplierRepository supplierRepo;
    private final BookRepository bookRepo;
    private final PurchaseOrderRepository poRepo;

    public ImportExportController(SupplierRepository supplierRepo, BookRepository bookRepo,
                                  PurchaseOrderRepository poRepo) {
        this.supplierRepo = supplierRepo;
        this.bookRepo = bookRepo;
        this.poRepo = poRepo;
    }

    @PostMapping("/suppliers/import")
    public String importSuppliers(@RequestParam("file") MultipartFile file) throws IOException {
        try (InputStream is = file.getInputStream();
             Workbook wb = new XSSFWorkbook(is)) {
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                Supplier s = new Supplier();
                s.setName(getCellString(row, 0));
                s.setAddress(getCellString(row, 1));
                s.setPhone(getCellString(row, 2));
                supplierRepo.save(s);
            }
        }
        return "OK";
    }

    @GetMapping("/suppliers/export")
    public ResponseEntity<byte[]> exportSuppliers() throws IOException {
        List<Supplier> list = supplierRepo.findAll();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // 写入 UTF-8 BOM，避免 Excel 打开乱码
        baos.write(0xEF);
        baos.write(0xBB);
        baos.write(0xBF);
        try (CSVWriter writer = new CSVWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
            writer.writeNext(new String[]{"名称", "地址", "电话"});
            for (Supplier s : list) {
                writer.writeNext(new String[]{s.getName(), s.getAddress(), s.getPhone()});
            }
        }
        byte[] data = baos.toByteArray();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=suppliers.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(data);
    }

    // 采购订单导出（CSV），按单据汇总一行
    @GetMapping("/purchase-orders/export")
    public ResponseEntity<byte[]> exportPurchaseOrders() throws IOException {
        List<PurchaseOrder> list = poRepo.findAll();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // 写入 UTF-8 BOM，避免 Excel 打开乱码
        baos.write(0xEF);
        baos.write(0xBB);
        baos.write(0xBF);
        try (CSVWriter writer = new CSVWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
            writer.writeNext(new String[]{"编号", "供应商", "收货日期", "状态", "总金额"});
            for (PurchaseOrder po : list) {
                String supplierName = po.getSupplier() != null ? po.getSupplier().getName() : "";
                String date = po.getReceiveDate() != null ? po.getReceiveDate().toString() : "";
                String total = po.getTotalAmount() != null ? po.getTotalAmount().toPlainString() : "0";
                writer.writeNext(new String[]{po.getCode(), supplierName, date, po.getStatus(), total});
            }
        }
        byte[] data = baos.toByteArray();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=purchase-orders.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(data);
    }

    private String getCellString(Row row, int idx){
        Cell cell = row.getCell(idx);
        if(cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue();
    }
}

