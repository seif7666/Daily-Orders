package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.dto.CartItemDTO;
import lombok.Data;
import lombok.ToString;

import java.util.List;
@Data
@ToString
public class ReceivedPlacedOrder {
    int orderID;
    List<CartItemDTO> cartItems;
}
