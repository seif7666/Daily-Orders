package com.org.dailyorders.DailyOrders.controller;

import org.springframework.stereotype.Controller;

@Controller
public class HomeController {

    public String home(){
        return "index";
    }
}
