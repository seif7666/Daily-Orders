package com.org.dailyorders.DailyOrders.dto;

public interface ItemAggregateDTO {
    int getItemId();
    String getName();
    float getPricePerItem();
    double getPrice();
    int getTotalCount();


}
