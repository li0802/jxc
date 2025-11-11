package com.example.bookshop.dto;

import lombok.Data;
import java.util.List;

@Data
public class GrnCreateReq {
    private Long poId;
    private Long locationId;
    private Long supplierId;
    private List<Item> items;

    @Data
    public static class Item {
        private Long bookId;
        private Double qty;
        private Double unitCost;
    }
}
