package com.org.dailyorders.DailyOrders.cfgs;

import com.org.dailyorders.DailyOrders.services.ParticipantDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomJWTFilter extends OncePerRequestFilter {

    private final ParticipantDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        System.out.println("doFilterInternal");
        try {
            String authorizationToken= null;
            for (Cookie cookie : request.getCookies()) {
                if (cookie.getName().equals("AuthToken")) {
                    authorizationToken = cookie.getValue();
                    break;
                }
            }
            if (authorizationToken != null) {
                System.out.println(authorizationToken);
                UsernamePasswordAuthenticationToken authentication;//= SecurityContextHolder.getContext().getAuthentication();
                UserDetails details = userDetailsService.loadUserByJWT(authorizationToken);
                authentication = new UsernamePasswordAuthenticationToken(details.getUsername(), details.getPassword(), details.getAuthorities());
                authentication.setDetails(details);
                SecurityContextHolder.setContext(SecurityContextHolder.createEmptyContext());
                SecurityContextHolder.getContext().setAuthentication(authentication);
                System.out.println("Authentication is "+ authentication.isAuthenticated());
                System.out.println(authentication.getDetails());
            }
        } catch (Exception e) {
//            throw new RuntimeException(e);
        } finally {
            filterChain.doFilter(request, response);
        }
    }
}

