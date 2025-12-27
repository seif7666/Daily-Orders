package com.org.dailyorders.DailyOrders.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Singular;
import lombok.ToString;

import java.util.List;
import java.util.Map;

@Data
@Builder
@ToString
public class PlacedOrderDTO {
    private int orderID;

    private Map<Integer,CartItemDTO> cartItems;
}
