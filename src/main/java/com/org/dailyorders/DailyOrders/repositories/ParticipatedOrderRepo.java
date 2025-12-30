package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import com.org.dailyorders.DailyOrders.model.Person;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipatedOrderRepo extends JpaRepository<ParticipatedOrder,Integer> {

    Optional<ParticipatedOrder> findByRestaurantOrderAndParticipant(RestaurantOrder restaurantOrder, Person participant);
    List<ParticipatedOrder> findByParticipantOrderBySettled(Person participant);

    List<ParticipatedOrder> findByRestaurantOrderAndSettledFalse(RestaurantOrder restaurantOrder);
}
