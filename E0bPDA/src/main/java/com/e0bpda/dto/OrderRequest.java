package com.e0bpda.dto;

import java.util.List;

public class OrderRequest {
    private int tableId;
    private int staffId;
    private List<OrderItem> items;

    public OrderRequest(int tableId, int staffId, List<OrderItem> items) {
        this.tableId = tableId;
        this.staffId = staffId;
        this.items = items;
    }

    public static class OrderItem {
        private int productId;
        private int quantity;

        public OrderItem(int productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}