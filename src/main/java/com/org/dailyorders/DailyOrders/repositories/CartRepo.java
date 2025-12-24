package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.model.CartItem;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartRepo extends CrudRepository<CartItem,Integer> {
}
