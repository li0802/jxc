package com.example.erp.service;

import com.example.erp.entity.Book;
import com.example.erp.repository.BookRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final BookRepository repo;

    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    public Page<Book> list(String q, Pageable pageable){
        String kw = q == null ? "" : q;
        return repo.findByTitleContainingIgnoreCaseOrIsbnContainingOrSkuContaining(kw, kw, kw, pageable);
    }

    public Book get(String sku){
        return repo.findBySku(sku).orElseThrow(() -> new EntityNotFoundException("Book not found"));
    }

    public Book create(Book book){
        if(repo.existsByIsbn(book.getIsbn()) || repo.existsBySku(book.getSku())){
            throw new IllegalArgumentException("ISBN or SKU already exists");
        }
        return repo.save(book);
    }

    public Book update(String sku, Book book){
        Book exist = get(sku);
        book.setId(exist.getId());
        book.setSku(exist.getSku());
        return repo.save(book);
    }

    public void delete(String sku){
        Book exist = get(sku);
        repo.deleteById(exist.getId());
    }
}
