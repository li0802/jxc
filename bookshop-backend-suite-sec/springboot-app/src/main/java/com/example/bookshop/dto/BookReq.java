package com.example.bookshop.dto;

public record BookReq(
    String isbn13,
    String internalSku,
    String title,
    String author,
    String publisher,
    Double listPrice,
    Double taxRate,
    Boolean enabled,
    Long categoryId
) {}

