package com.example.erp.controller;

import com.example.erp.entity.Book;
import com.example.erp.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@CrossOrigin
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public Page<Book> list(@RequestParam(value = "q", required = false) String q, Pageable pageable){
        return service.list(q, pageable);
    }

    @GetMapping("/{sku}")
    public Book get(@PathVariable String sku){
        return service.get(sku);
    }

    @PostMapping
    public Book create(@RequestBody Book book){
        return service.create(book);
    }

    @PutMapping("/{sku}")
    public Book update(@PathVariable String sku, @RequestBody Book book){
        return service.update(sku, book);
    }

    @DeleteMapping("/{sku}")
    public void delete(@PathVariable String sku){
        service.delete(sku);
    }
}
