package com.org.dailyorders.DailyOrders.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@RequiredArgsConstructor
public class OrderStatusDTO {
    private final int orderNumber;
    private final LocalDate orderDate;
    @Getter
    private final String message;
    @Getter
    private final boolean hasToPay;

    public String getOrderNumber(){
        return String.format("Order #%d\t%s", orderNumber,orderDate);
    }

}
