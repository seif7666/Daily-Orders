package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.dto.CartItemDTO;
import com.org.dailyorders.DailyOrders.dto.PersonDetails;
import com.org.dailyorders.DailyOrders.dto.PlacedOrderDTO;
import com.org.dailyorders.DailyOrders.services.OrderService;
import com.org.dailyorders.DailyOrders.services.ParticipantDetailsService;
import com.org.dailyorders.DailyOrders.services.ParticipatedOrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final ParticipatedOrderService participatedOrderService;
    private final ParticipantDetailsService participantDetailsService;

    @RequestMapping("/join-order")
    public String joinOrder(Model model) {
        model.addAttribute("orders", orderService.getOpenedOrders());
        return "joinOrder";
    }

    @RequestMapping("/placeOrder")
    public String placeOrderView(@RequestParam int orderId, Model model, HttpServletRequest servletRequest) {
        String username= Helper.getUsernameFromCookie(servletRequest);
        PersonDetails personDetails;
        try {
            personDetails = this.participantDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            return "redirect:/login";
        }
        PlacedOrderDTO placedOrderDTOList = participatedOrderService.retrieveRestaurantItems(personDetails.getPerson(), orderId);
        model.addAttribute("placedOrder", placedOrderDTOList);
        return "placeOrder";
    }

    @PostMapping("/placeOrder")
    @ResponseBody
    public ResponseEntity<String> placeOrder(@RequestBody ReceivedPlacedOrder placedOrderDTO, HttpServletRequest servletRequest) {
        String username= Helper.getUsernameFromCookie(servletRequest);
        PersonDetails personDetails;
        try {
            personDetails = this.participantDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String message= participatedOrderService.placeOrder(placedOrderDTO,personDetails.getPerson());
        if(message!=null && !message.trim().isEmpty()){
            return new ResponseEntity<>(message,HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>("Success", HttpStatus.CREATED);
    }
}


