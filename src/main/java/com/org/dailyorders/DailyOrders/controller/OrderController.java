package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.dto.CartItemDTO;
import com.org.dailyorders.DailyOrders.dto.ItemAggregateDTO;
import com.org.dailyorders.DailyOrders.dto.PersonDetails;
import com.org.dailyorders.DailyOrders.dto.PlacedOrderDTO;
import com.org.dailyorders.DailyOrders.model.*;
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
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.concurrent.atomic.DoubleAccumulator;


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
        ParticipatedOrder participatedOrder = participatedOrderService.retreiveParticipantOrder(personDetails.getPerson(), orderId);
        model.addAttribute("participatedOrderID", participatedOrder.getId());
        List<CartItem>cartItems= participatedOrderService.fillCartItems(participatedOrder);
        model.addAttribute("cartItems", cartItems);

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

    @RequestMapping("order/{id}")
    public ModelAndView getOpenedOrderDetails(@PathVariable int id, HttpServletRequest servletRequest, ModelAndView modelAndView) {
        System.out.println("ID" + id);
        RestaurantOrder order = this.orderService.getOrderById(id);
        modelAndView.addObject("restaurantName", order.getRestaurant().getName());
        List<ParticipatedOrder> participatedOrderList= participatedOrderService.getAllParticipantOrdersForOrder(order);
        modelAndView.addObject("participatedOrders", participatedOrderList);
        List<ItemAggregateDTO> cartItemsDTOs= this.participatedOrderService.getCombinedItemsForOrder(order);
        modelAndView.addObject("items", cartItemsDTOs);
        double price= cartItemsDTOs.stream().map(c->c.getPrice()*c.getTotalCount()).reduce( 0.0, Double::sum);
        modelAndView.addObject("price", price);
        modelAndView.addObject("isOpened",order.getStatus().equals(OrderStatus.OPENED.toString()));
        modelAndView.addObject("isPending",order.getStatus().equals(OrderStatus.PENDING.toString()));
        modelAndView.addObject("orderId",order.getOrderID());
        modelAndView.setViewName("orderDetails");
        return modelAndView;
    }

    @PutMapping("order/{id}")
    public ResponseEntity<String> updateOrder(@PathVariable int id){
        this.orderService.updateOrderStatus(id);
        return new ResponseEntity<>("Success", HttpStatus.OK);
    }

    @DeleteMapping("order/{id}")
    public ResponseEntity<String> deleteOrder(@PathVariable int id){
        this.orderService.deleteOrder(id);
        return new ResponseEntity<>("Success", HttpStatus.OK);
    }

    @PutMapping("/order/{orderId}/settle")
    @ResponseBody
    public ResponseEntity<String> settleOrder(@PathVariable int orderId, HttpServletRequest  servletRequest){
        String username= Helper.getUsernameFromCookie(servletRequest);
        PersonDetails personDetails;
        try {
            personDetails = this.participantDetailsService.loadUserByUsername(username);
            System.out.println(personDetails.getPerson().getName());
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        this.participatedOrderService.settleOrder(orderId);
        return new ResponseEntity<>("Success", HttpStatus.OK);

    }


    @PutMapping("/item/{id}")
    @ResponseBody
    public ResponseEntity<String> updateItem(@PathVariable int id, @RequestBody Item item){
        this.participatedOrderService.updateItemPrice(id, item.getPrice());
        return new ResponseEntity<>("Success", HttpStatus.OK);
    }
}


