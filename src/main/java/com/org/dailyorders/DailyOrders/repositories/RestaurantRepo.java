package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.model.Restaurant;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RestaurantRepo extends CrudRepository<Restaurant,Integer> {

    public Optional<Restaurant> findByName(String name);
}
