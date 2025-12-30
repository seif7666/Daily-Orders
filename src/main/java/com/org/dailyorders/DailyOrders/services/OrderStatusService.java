package com.org.dailyorders.DailyOrders.services;

import com.org.dailyorders.DailyOrders.dto.OrderStatusDTO;
import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import com.org.dailyorders.DailyOrders.model.Person;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import com.org.dailyorders.DailyOrders.repositories.ParticipatedOrderRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderStatusService {

    private final ParticipatedOrderRepo participatedOrderRepo;

    public List<OrderStatusDTO> getPersonsOrders(Person person) {
        List<ParticipatedOrder> participatedOrders = this.participatedOrderRepo.findByParticipantOrderBySettled(person);
        participatedOrders= participatedOrders.stream().filter(po->po.getRestaurantOrder().isClosed()).toList();
        List<OrderStatusDTO> orderStatusDTOS = new ArrayList<>();
        participatedOrders.forEach(participatedOrder -> {
            String message = this.getStatusMessage(participatedOrder);
            orderStatusDTOS.add(new OrderStatusDTO(
                    participatedOrder.getRestaurantOrder().getOrderID(),
                    participatedOrder.getRestaurantOrder().getOrderDate(),
                    message,
                    this.doesParticipantOwes(participatedOrder)
            ));
        });
        return orderStatusDTOS;
    }

    private boolean doesParticipantOwes(ParticipatedOrder participatedOrder) {
        System.out.println("----------------------------------------------------------------");
        System.out.println(participatedOrder.getParticipant());
        System.out.println(participatedOrder.getRestaurantOrder().getCreatedBy());
        System.out.println(participatedOrder.getRestaurantOrder().getCreatedBy().equals(participatedOrder.getParticipant()));
        if(participatedOrder.getRestaurantOrder().getCreatedBy().equals(participatedOrder.getParticipant())){
            return false;
        }
        return !participatedOrder.isSettled();
    }
    private String getStatusMessage(ParticipatedOrder participatedOrder) {
        RestaurantOrder restaurantOrder = participatedOrder.getRestaurantOrder();
        System.out.println("/////////////////////////////////////////////");
        System.out.println(restaurantOrder.getCreatedBy());
        System.out.println(participatedOrder.getParticipant());
        if(restaurantOrder.getCreatedBy().equals(participatedOrder.getParticipant())){
            //He is Owed.
            return  getMessageForOwings(participatedOrder);
        }
        //He owes
        return getWhoIsOwed(participatedOrder);
    }

    private String getWhoIsOwed(ParticipatedOrder participatedOrder) {
        if(participatedOrder.isSettled())
            return "This order is settled.";
        return String.format("You owe %s %f EGP",participatedOrder.getRestaurantOrder().getCreatedBy().getName(),participatedOrder.getPrice());

    }

    private String getMessageForOwings(ParticipatedOrder participatedOrder) {
        List<ParticipatedOrder> notSettledOrders=this.participatedOrderRepo.findByRestaurantOrderAndSettledFalse(participatedOrder.getRestaurantOrder());
        notSettledOrders=notSettledOrders.stream().filter(p->!p.equals(participatedOrder)).toList();
        if(notSettledOrders.isEmpty())
            return "All participants have been settled";
        StringBuilder message= new StringBuilder();
        for(ParticipatedOrder order :  notSettledOrders){
            message.append(String.format("%s owes you %f EGP, ",order.getParticipant().getName(),order.getPrice()));
        }
        return message.toString();
    }


}
