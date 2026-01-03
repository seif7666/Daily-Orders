package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.dto.ItemAggregateDTO;
import com.org.dailyorders.DailyOrders.dto.PersonOwingDTO;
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
    List<ParticipatedOrder> findByParticipantAndSettledIsFalse(Person participant);

    List<ParticipatedOrder> findByRestaurantOrderAndSettledFalse(RestaurantOrder restaurantOrder);

    List<ParticipatedOrder> findByRestaurantOrder(RestaurantOrder order);

    @Query(
            nativeQuery = true,
            value = """
                    SELECT i.id AS itemId,i.name AS 'Name', i.price  as 'PricePerItem' , i.price AS 'PRICE' , sum(ci.quantity )  as 'TotalCount'
                                                                                FROM participated_order po
                                                                                        join cart_item ci on ci.participated_order_id = po.id
                                                                                        join item i ON i.id = ci.item_id
                                                                                            where po.restaurant_order_orderid =:orderId
                                                            		                            group by  i.price , i.name, i.id,i.price\s
                    """
    )
    List<ItemAggregateDTO> getAggregatedItemsForOrder(int orderId);
    @Query(
            nativeQuery = true,
            value = """
                    SELECT owing.name name ,po.price price  FROM participated_order po\s
                            		JOIN restaurant_order ro on ro.orderid =po.restaurant_order_orderid
                            		JOIN person owing on po.participant_id =owing.id\s
                            		WHERE ro.created_by_id =:personID AND po.settled =0
                                        AND ro.created_by_id <> po.participant_id
                    """
    )
    List<PersonOwingDTO> getOwedPersons(int personID);

    @Query(
            nativeQuery = true,
            value = """
                    SELECT po.*  FROM participated_order po
                                                		JOIN cart_item ci on ci.participated_order_id =po.id\s
                                                		JOIN item i on i.id =ci.item_id\s
                                                		JOIN restaurant_order ro on ro.orderid =po.restaurant_order_orderid\s
                                                		WHERE\s
                                                			ro.status <> 'CLOSED'
                                                            AND i.id  =:itemId
                    """
    )
    List<ParticipatedOrder> getAllOrdersUsingTheItemAndOpened(int itemId);
}
