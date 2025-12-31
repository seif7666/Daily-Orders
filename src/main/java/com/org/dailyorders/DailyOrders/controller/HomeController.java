package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.dto.OrderDTO;
import com.org.dailyorders.DailyOrders.dto.OrderStatusDTO;
import com.org.dailyorders.DailyOrders.dto.PersonDetails;
import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import com.org.dailyorders.DailyOrders.model.Restaurant;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import com.org.dailyorders.DailyOrders.services.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final RestaurantService restaurantService;
    private final OrderService orderService;
    private final OrderStatusService orderStatusService;
    private final ParticipantDetailsService participantDetailsService;

    @GetMapping("/")
    public String home(Model model, HttpServletRequest request) {
        String username = Helper.getUsernameFromCookie(request);
        PersonDetails personDetails;
        try {
            personDetails = this.participantDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            return "redirect:/login";
        }
        model.addAttribute("person", personDetails.getPerson());
        List<OrderDTO> restaurantOrders = this.orderService.getPersonOpenedOrders(personDetails.getPerson());
        model.addAttribute("openedOrders", restaurantOrders);
        Map<Integer,String> unsettledOrderMessages= this.orderStatusService.getUnsettledOrders(personDetails.getPerson());
        model.addAttribute("unsettledOrderMessages", unsettledOrderMessages);
        List<String> owedOrderMessages= this.orderStatusService.getOwedToOrders(personDetails.getPerson());
        model.addAttribute("owedOrderMessages", owedOrderMessages);
        return "index";
    }

    @GetMapping("createOrder")
    public String createOrder(Model model) {
        model.addAttribute("restaurants", restaurantService.getAll());
        return "create-order";
    }

    @RequestMapping("/createFromExistingRestaurant")
    public ModelAndView createFromExistingRestaurant(@RequestParam Integer restaurantID, ModelAndView model, HttpServletRequest request) {
        String username = Helper.getUsernameFromCookie(request);
        PersonDetails personDetails;
        try {
            personDetails = this.participantDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            model.setViewName("redirect:/login");
            return model;
        }
        if (orderService.isAnotherOrderForTheRestaurantOpen(restaurantID)) {
            System.out.println("Order already exists");
            model.getModel().put("ErrorMessage", "There is another order already created for this restaurant!");
            model.getModel().put("restaurants", restaurantService.getAll());
            model.setViewName("create-order");
            model.setStatus(HttpStatus.NOT_ACCEPTABLE);
            return model;
        }
        orderService.createNewOrder(personDetails.getPerson(), restaurantID);
        model.setViewName("redirect:/");
        return model;
    }

    @PostMapping("/createNewRestaurant")
    public ModelAndView createNewRestaurant(Restaurant restaurant, ModelAndView model) {
        try {
            restaurantService.createNewRestaurant(restaurant);
            model.setViewName("create-order");
            model.getModel().put("restaurants", restaurantService.getAll());
            model.setStatus(HttpStatus.CREATED);
            model.getModel().put("ErrorMessage", "Restaurant created successfully, you can create an order now for it!");
        } catch (Exception e) {
            e.printStackTrace();
            model.getModel().put("ErrorMessage", e.getMessage());
            model.getModel().put("restaurants", restaurantService.getAll());
            model.setStatus(HttpStatus.NOT_ACCEPTABLE);
            model.setViewName("create-order");
        }
        return model;
    }
}
