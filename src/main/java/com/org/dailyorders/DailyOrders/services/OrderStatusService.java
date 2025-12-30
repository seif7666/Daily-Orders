package com.org.dailyorders.DailyOrders.services;

import com.org.dailyorders.DailyOrders.dto.OrderStatusDTO;
import com.org.dailyorders.DailyOrders.dto.PersonOwingDTO;
import com.org.dailyorders.DailyOrders.model.OrderStatus;
import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import com.org.dailyorders.DailyOrders.model.Person;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import com.org.dailyorders.DailyOrders.repositories.ParticipatedOrderRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderStatusService {

    private final ParticipatedOrderRepo participatedOrderRepo;




    public Map<Integer, String> getUnsettledOrders(Person person) {
        Map<Integer,String>map= new HashMap<>();
        List<ParticipatedOrder>orders= this.participatedOrderRepo.findByParticipantAndSettledIsFalse(person);
        for(ParticipatedOrder order:orders){
            if(order.getRestaurantOrder().getStatus().equals(OrderStatus.OPENED.toString()))
                continue;
            if(order.getParticipant().equals(order.getRestaurantOrder().getCreatedBy()))
                continue;
            map.put(Math.toIntExact(order.getId()),
                    String.format("You owe %s %.2f EGP",order.getRestaurantOrder().getCreatedBy().getName(),order.getPrice()));
        }
        return map;
    }

    public List<String> getOwedToOrders(Person person) {
        List<PersonOwingDTO> personOwingDTOS= this.participatedOrderRepo.getOwedPersons(person.getID());
        List<String> list= new ArrayList<>();
        for(PersonOwingDTO personOwingDTO:personOwingDTOS){
            list.add(String.format("%s owes you %f EGP",personOwingDTO.getName(),personOwingDTO.getPrice()));
        }
        return list;
    }
}
