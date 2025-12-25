package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.dto.PlacedOrderDTO;
import com.org.dailyorders.DailyOrders.services.OrderService;
import com.org.dailyorders.DailyOrders.services.ParticipatedOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final ParticipatedOrderService participatedOrderService;

    @RequestMapping("/join-order")
    public String joinOrder(Model model){
        model.addAttribute("orders",orderService.getOpenedOrders());
        return "joinOrder";
    }

    @RequestMapping("/placeOrder")
    public String joinOrder(@RequestParam int orderId, Model model){
        PlacedOrderDTO placedOrderDTOList= participatedOrderService.retrieveRestaurantItems(0,orderId);
        model.addAttribute("placedOrder",placedOrderDTOList);
        return "joinOrder";
    }
}
