package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.dto.OrderDTO;
import com.org.dailyorders.DailyOrders.model.Person;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<RestaurantOrder, Integer> {

    @Query(nativeQuery = true, value = "SELECT COUNT(*)  FROM  restaurant_order O where O.restaurant_id = :restaurantId and O.status = 'OPENED'")
    int isOrderOpenForTheRestaurant(@Param("restaurantId") int restaurantId);

    List<RestaurantOrder> findByStatus(String status);

    List<RestaurantOrder> findByCreatedByAndStatusNotLike(Person person, String string);
}
