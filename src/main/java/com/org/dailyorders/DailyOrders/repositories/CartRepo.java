package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.model.CartItem;
import com.org.dailyorders.DailyOrders.model.Item;
import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepo extends CrudRepository<CartItem,Integer> {
    Optional<CartItem> findByParticipatedOrderAndItem(ParticipatedOrder participatedOrder, Item item);
}
