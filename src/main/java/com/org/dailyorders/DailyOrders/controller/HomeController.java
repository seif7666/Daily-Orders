package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.model.Restaurant;
import com.org.dailyorders.DailyOrders.services.OrderService;
import com.org.dailyorders.DailyOrders.services.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final RestaurantService restaurantService;
    private final OrderService orderService;

    @GetMapping("/")
    public String home(Model model){
        return "index";
    }

    @GetMapping("createOrder")
    public String createOrder(Model model){
        model.addAttribute("restaurants", restaurantService.getAll());
        return "create-order";
    }

    @RequestMapping("/createFromExistingRestaurant")
    public ModelAndView createFromExistingRestaurant(@RequestParam Integer restaurantID, ModelAndView model){
        System.out.println("createFromExistingRestaurant called");
        if(orderService.isAnotherOrderForTheRestaurantOpen(restaurantID)){
            System.out.println("Order already exists");
            model.getModel().put("ErrorMessage","There is another order already created for this restaurant!");
            model.getModel().put("restaurants", restaurantService.getAll());
            model.setViewName("create-order");
            model.setStatus(HttpStatus.NOT_ACCEPTABLE);
            return model;
        }
        System.out.println("Created");
        orderService.createNewOrder(0,restaurantID);
        model.setStatus(HttpStatus.CREATED);
        model.setViewName("index");
        return model;
    }

    @PostMapping("/createNewRestaurant")
    public ModelAndView createNewRestaurant(Restaurant restaurant, ModelAndView model){
        try{
            restaurantService.createNewRestaurant(restaurant);
            model.setStatus(HttpStatus.CREATED);
            model.setViewName("index");
        }catch(Exception e){
            model.getModel().put("ErrorMessage",e.getMessage());
            model.getModel().put("restaurants", restaurantService.getAll());
            model.setStatus(HttpStatus.NOT_ACCEPTABLE);
            model.setViewName("create-order");
        }
        return model;
    }
}
