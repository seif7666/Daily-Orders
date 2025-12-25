package com.org.dailyorders.DailyOrders.dto;

import com.org.dailyorders.DailyOrders.model.OrderStatus;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class OrderDTO {
    private int orderId;
    private String restaurantName;
    private OrderStatus orderStatus;
}
