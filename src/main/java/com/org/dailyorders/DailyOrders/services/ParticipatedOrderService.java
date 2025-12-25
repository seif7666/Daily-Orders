package com.org.dailyorders.DailyOrders.services;

import com.org.dailyorders.DailyOrders.dto.CartItemDTO;
import com.org.dailyorders.DailyOrders.dto.PlacedOrderDTO;
import com.org.dailyorders.DailyOrders.model.CartItem;
import com.org.dailyorders.DailyOrders.model.Item;
import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import com.org.dailyorders.DailyOrders.repositories.ItemRepo;
import com.org.dailyorders.DailyOrders.repositories.OrderRepository;
import com.org.dailyorders.DailyOrders.repositories.ParticipatedOrderRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ParticipatedOrderService {
    private final ParticipatedOrderRepo participatedOrderRepo;
    private final OrderRepository orderRepository;
    private final ItemRepo itemRepo;


    public PlacedOrderDTO retrieveRestaurantItems(int personId, int orderId) {
        RestaurantOrder order = orderRepository.findById(orderId).get();
        PlacedOrderDTO participatedOrder = PlacedOrderDTO.builder().orderID(orderId).cartItems(new HashMap<>()).build();
        Optional<ParticipatedOrder> participatedOrderOptional = this.participatedOrderRepo.findByRestaurantOrderAndParticipant(order, null);
        participatedOrderOptional.ifPresent(value -> fillCartItemWithPersistentValues(participatedOrder, value));
        List<Item> items = itemRepo.findByRestaurant(order.getRestaurant());
        Map<Integer, CartItemDTO> cartItems = participatedOrder.getCartItems();
        for (Item item : items) {
            cartItems.putIfAbsent(item.getId(),
                    CartItemDTO.builder()
                            .itemID(item.getId())
                            .itemName(item.getName())
                            .quantity(0)
                            .build());
        }
        return participatedOrder;
    }

    private void fillCartItemWithPersistentValues(PlacedOrderDTO participatedOrder, ParticipatedOrder participatedOrder1) {
        for(CartItem item: participatedOrder1.getCartItems())
            participatedOrder.getCartItems().put(item.getItem().getId(), CartItemDTO.builder()
                    .itemID(item.getItem().getId())
                    .itemName(item.getItem().getName())
                    .quantity(item.getQuantity())
                    .build()
            );
    }
}