package com.swiftlogic.esb.Models;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private String orderId;
    private String customerId;
    private Instant orderDate;
    private List<Package> packages;
    private double totalAmount;
    private OrderStatus status;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private String priority;
    private String totalValue;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private String itemId;
        private String name;
        private int quantity;
        private double price;
    }
}
