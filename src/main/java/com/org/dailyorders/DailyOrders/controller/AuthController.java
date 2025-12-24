package com.org.dailyorders.DailyOrders.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {
    @GetMapping("/signup")
    public String signUp(){
        return "signup";
    }
    @GetMapping("/login")
    public String signIn(){
        return "login";
    }
}
