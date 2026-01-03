package com.org.dailyorders.DailyOrders.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class ItemAggregateDTO {
    private final int itemId;
    private final String name;
    private final float pricePerItem;
    private final double price;
    private final int totalCount;


}
