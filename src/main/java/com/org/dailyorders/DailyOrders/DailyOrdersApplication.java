package com.org.dailyorders.DailyOrders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class DailyOrdersApplication {

	public static void main(String[] args) {
		SpringApplication.run(DailyOrdersApplication.class, args);
	}

}
