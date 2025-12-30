package com.org.dailyorders.DailyOrders.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Slf4j
@Component
public class LoggingAspect {
    private static final String execution="execution(* com.org.dailyorders.DailyOrders.services.*.*(..)) || execution(* com.org.dailyorders.DailyOrders.controller.*.*(..)) || execution(* com.org.dailyorders.DailyOrders.repositories.*.*(..))";

//    @Before(execution)
    public  void logBefore( JoinPoint joinPoint) {
        log.info("Entering the method {}\n", joinPoint.getSignature().getName());
    }

//    @After(execution)
    public  void logAfter( JoinPoint joinPoint) {
        log.info("Exiting the method {}\n", joinPoint.getSignature().getName());
    }


}
