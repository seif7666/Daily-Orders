package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.model.Item;
import com.org.dailyorders.DailyOrders.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepo extends JpaRepository<Item,Integer> {
    List<Item> findByRestaurant(Restaurant restaurant);

    Item findByRestaurantAndName(Restaurant restaurant, String itemName);
}
