package com.org.dailyorders.DailyOrders.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class CartItemDTO {
    private int itemID;
    private String itemName;
    private int quantity;
    private float pricePerItem;
}
