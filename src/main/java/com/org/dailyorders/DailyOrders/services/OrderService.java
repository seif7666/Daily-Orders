package com.org.dailyorders.DailyOrders.services;

import com.org.dailyorders.DailyOrders.dto.OrderDTO;
import com.org.dailyorders.DailyOrders.dto.PersonDetails;
import com.org.dailyorders.DailyOrders.dto.PlacedOrderDTO;
import com.org.dailyorders.DailyOrders.model.OrderStatus;
import com.org.dailyorders.DailyOrders.model.Person;
import com.org.dailyorders.DailyOrders.model.Restaurant;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import com.org.dailyorders.DailyOrders.repositories.OrderRepository;
import com.org.dailyorders.DailyOrders.repositories.PersonRepo;
import lombok.RequiredArgsConstructor;
import org.aspectj.weaver.ast.Or;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final RestaurantService restaurantService;
    private final PersonRepo personRepo;
    private final ParticipatedOrderService participatedOrderService;

    public void createNewOrder(Person person, int restaurantId) {
        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);
        RestaurantOrder restaurantOrder = new RestaurantOrder();
        restaurantOrder.setRestaurant(restaurant);
        restaurantOrder.setCreatedBy(person);
        restaurantOrder.setStatus(OrderStatus.OPENED.toString());
        orderRepository.save(restaurantOrder);
        System.out.println(orderRepository.count());
    }

    public boolean isAnotherOrderForTheRestaurantOpen(int restaurantId) {
        boolean flag = orderRepository.isOrderOpenForTheRestaurant(restaurantId) > 0;
        orderRepository.findAll().forEach(System.out::println);
        System.out.println(flag);
        return flag;
    }

    public List<OrderDTO> getOpenedOrders() {
        List<RestaurantOrder> orders = orderRepository.findByStatus(OrderStatus.OPENED.toString());
        List<OrderDTO> ordersDTO = new ArrayList<>();
        orders.forEach(order -> {
            ordersDTO.add(
                    OrderDTO.builder()
                            .restaurantName(order.getRestaurant().getName())
                            .orderId(order.getOrderID())
                            .build());
        });
        return ordersDTO;
    }

    public List<OrderDTO> getPersonOpenedOrders(Person person) {
        List<RestaurantOrder> restaurantOrders = this.orderRepository.findByCreatedByAndStatusNotLike(person, OrderStatus.CLOSED.toString());
        List<OrderDTO> ordersDTO = new LinkedList<>();
        restaurantOrders.forEach(order ->
                ordersDTO.add(OrderDTO.builder()
                        .restaurantName(order.getRestaurant().getName())
                        .orderId(order.getOrderID())
                        .build())
        );
        return ordersDTO;
    }

    public RestaurantOrder getOrderById(int id) {
        return orderRepository.findById(id).orElse(null);
    }

    public void updateOrderStatus(int id) {
        RestaurantOrder order=  orderRepository.findById(id).orElse(null);
        String newStatus="";
        if(order.getStatus().equals(OrderStatus.OPENED.toString()))
            newStatus=OrderStatus.PENDING.toString();
        else
            newStatus= OrderStatus.CLOSED.toString();
        order.setStatus(newStatus);
        this.orderRepository.save(order);
    }

    public void deleteOrder(int id) {
        this.orderRepository.deleteById(id);
    }


}
