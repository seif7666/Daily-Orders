package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.dto.CartItemDTO;
import com.org.dailyorders.DailyOrders.dto.PlacedOrderDTO;
import com.org.dailyorders.DailyOrders.services.OrderService;
import com.org.dailyorders.DailyOrders.services.ParticipatedOrderService;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final ParticipatedOrderService participatedOrderService;

    @RequestMapping("/join-order")
    public String joinOrder(Model model) {
        model.addAttribute("orders", orderService.getOpenedOrders());
        return "joinOrder";
    }

    @RequestMapping("/placeOrder")
    public String joinOrder(@RequestParam int orderId, Model model) {
        PlacedOrderDTO placedOrderDTOList = participatedOrderService.retrieveRestaurantItems(0, orderId);
        model.addAttribute("placedOrder", placedOrderDTOList);
        return "placeOrder";
    }

    @PostMapping("/placeOrder")
    @ResponseBody
    public ResponseEntity<String> placeOrder(@RequestBody ReceivedPlacedOrder placedOrderDTO) {
        try{
            participatedOrderService.placeOrder(placedOrderDTO,0);
        }catch (Exception e){
            e.printStackTrace();
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>("Success", HttpStatus.CREATED);
    }
}


