package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParticipatedOrderRepo extends JpaRepository<ParticipatedOrder,Integer> {
}
