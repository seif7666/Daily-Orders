package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.model.Restaurant;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(){
        return "index";
    }

    @GetMapping("createOrder")
    public ModelAndView createOrder(ModelAndView mv){
        mv.setViewName("createOrder");
        return mv;
    }

    @PostMapping("createOrder")
    public ModelAndView createNewOrder(ModelAndView mv){
        Restaurant restaurant = mv.getModel().get("restaurant");
        mv.setViewName("createOrder");
        return mv;
    }
}
