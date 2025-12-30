package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.dto.ItemAggregateDTO;
import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import com.org.dailyorders.DailyOrders.model.Person;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipatedOrderRepo extends JpaRepository<ParticipatedOrder,Integer> {

    Optional<ParticipatedOrder> findByRestaurantOrderAndParticipant(RestaurantOrder restaurantOrder, Person participant);
    List<ParticipatedOrder> findByParticipantOrderBySettled(Person participant);

    List<ParticipatedOrder> findByRestaurantOrderAndSettledFalse(RestaurantOrder restaurantOrder);

    List<ParticipatedOrder> findByRestaurantOrder(RestaurantOrder order);

    @Query(
            nativeQuery = true,
            value = """
                    SELECT i.name AS 'Name' , i.price AS 'PRICE' , sum(ci.quantity )  as 'TotalCount'
                                                            FROM participated_order po
                                                                    join cart_item ci on ci.participated_order_id = po.id
                                                                    join item i ON i.id = ci.item_id
                                                                        where po.restaurant_order_orderid =:orderId
                                        		                            group by  i.price , i.name
                    """
    )
    List<ItemAggregateDTO> getAggregatedItemsForOrder(int orderId);
}
