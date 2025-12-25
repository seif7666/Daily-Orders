package com.org.dailyorders.DailyOrders.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartItemDTO {
    private int itemID;
    private String itemName;
    private int quantity;
}
