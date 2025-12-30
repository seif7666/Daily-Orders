package com.org.dailyorders.DailyOrders.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Base64;

public class Helper {

    public static String getUsernameFromCookie(HttpServletRequest request) {
        try {
            Cookie[] cookies = request.getCookies();
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("AuthToken")) {
                    return new String(Base64.getDecoder().decode(cookie.getValue().getBytes()));
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
