package com.example.bookshop.dto;

import lombok.Data;
import java.util.List;

@Data
public class SalesOrderCreateReq {
    private Long customerId;
    private Long locationId;
    private List<Item> items;

    @Data
    public static class Item {
        private Long bookId;
        private Double qty;
        private Double unitPrice;
        private Double discount;
        private Double taxRate;
    }
}

