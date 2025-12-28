package com.org.dailyorders.DailyOrders.controller;

import com.org.dailyorders.DailyOrders.repositories.PersonRepo;
import com.org.dailyorders.DailyOrders.services.ParticipantDetailsService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final ParticipantDetailsService participantDetailsService;

    @GetMapping("/signup")
    public ModelAndView signUp(ModelAndView modelAndView) {
        modelAndView.setViewName("signup");
        return modelAndView;
    }

    @GetMapping("/login")
    public ModelAndView signIn(ModelAndView modelAndView) {
        modelAndView.setViewName("login");
        return modelAndView;
    }

    @PostMapping("/signup")
    public ModelAndView signUp(@RequestParam String userName, @RequestParam String fullName, ModelAndView modelAndView) {
        String message=this.participantDetailsService.signUp(userName,fullName);
        if(message!=null){
            modelAndView.addObject("errorMessage","There is another account associated with this username.");
            modelAndView.setStatus(HttpStatus.NOT_ACCEPTABLE);
            modelAndView.setViewName("signup");
            return modelAndView;
        }
        modelAndView.setViewName("redirect:/login");
        return modelAndView;
    }

    @PostMapping(value = "/login")
    public String signIn(@RequestParam String userName, HttpServletResponse response) {
        String token=this.participantDetailsService.login(userName);
        if(token==null)
            return "redirect:/login";
        System.out.println(token);
        Cookie cookie=new Cookie("AuthToken",token);
        response.addCookie(cookie);
        return "redirect:/";
    }
}
