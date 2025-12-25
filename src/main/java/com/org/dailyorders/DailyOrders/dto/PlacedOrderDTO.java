package com.org.dailyorders.DailyOrders.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Singular;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class PlacedOrderDTO {
    private int orderID;

    @Singular(value="cartItem")
    private Map<Integer,CartItemDTO> cartItems;
}
