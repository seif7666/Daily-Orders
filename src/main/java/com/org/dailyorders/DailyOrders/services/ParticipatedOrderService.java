package com.org.dailyorders.DailyOrders.services;

import com.org.dailyorders.DailyOrders.OrderException;
import com.org.dailyorders.DailyOrders.controller.ReceivedPlacedOrder;
import com.org.dailyorders.DailyOrders.dto.CartItemDTO;
import com.org.dailyorders.DailyOrders.dto.PlacedOrderDTO;
import com.org.dailyorders.DailyOrders.model.CartItem;
import com.org.dailyorders.DailyOrders.model.Item;
import com.org.dailyorders.DailyOrders.model.ParticipatedOrder;
import com.org.dailyorders.DailyOrders.model.RestaurantOrder;
import com.org.dailyorders.DailyOrders.repositories.CartRepo;
import com.org.dailyorders.DailyOrders.repositories.ItemRepo;
import com.org.dailyorders.DailyOrders.repositories.OrderRepository;
import com.org.dailyorders.DailyOrders.repositories.ParticipatedOrderRepo;
import jakarta.persistence.criteria.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ParticipatedOrderService {
    private final ParticipatedOrderRepo participatedOrderRepo;
    private final OrderRepository orderRepository;
    private final ItemRepo itemRepo;
    private final RestaurantService restaurantService;
    private final CartRepo cartRepo;


    public PlacedOrderDTO retrieveRestaurantItems(int personId, int orderId) {
        RestaurantOrder order = orderRepository.findById(orderId).get();
        PlacedOrderDTO participatedOrder = PlacedOrderDTO.builder().orderID(orderId).build();
        participatedOrder.setCartItems(new HashMap<>());
        Optional<ParticipatedOrder> participatedOrderOptional = this.participatedOrderRepo.findByRestaurantOrderAndParticipant(order, null);
        participatedOrderOptional.ifPresent(value -> fillCartItemWithPersistentValues(participatedOrder, value));
        List<Item> items = itemRepo.findByRestaurant(order.getRestaurant());
        Map<Integer, CartItemDTO> cartItems = participatedOrder.getCartItems();
        for (Item item : items) {
            CartItemDTO cartItemDTO = new CartItemDTO();
            cartItemDTO.setItemID(item.getId());
            cartItemDTO.setItemName(item.getName());
            cartItemDTO.setQuantity(0);
            if(!cartItems.containsKey(cartItemDTO.getItemID()))
                cartItems.put(cartItemDTO.getItemID(), cartItemDTO);
        }
        return participatedOrder;
    }

    private void fillCartItemWithPersistentValues(PlacedOrderDTO dto, ParticipatedOrder participatedOrder1) {
        for(CartItem item: participatedOrder1.getCartItems()){
            CartItemDTO cartItemDTO = new CartItemDTO();
            cartItemDTO.setItemID(item.getItem().getId());
            cartItemDTO.setItemName(item.getItem().getName());
            cartItemDTO.setQuantity(item.getQuantity());
            dto.getCartItems().put(item.getItem().getId(), cartItemDTO);
        }
        System.out.println(dto);
    }

    /*
        1- Check whether this order will be new or updated.
        2- Check newly Items added to the restaurant.
        3- Start updating the order.
     */
//    @Transactional(rollbackFor=Exception.class)
    public String  placeOrder(ReceivedPlacedOrder placedOrderDTO, int personId) {
        RestaurantOrder order = orderRepository.findById(placedOrderDTO.getOrderID()).get();
        ParticipatedOrder participatedOrder= getExistingOrCreateNewPlacedOrder(order,personId);

        String error=restaurantService.checkAddedItems(order.getRestaurant(),placedOrderDTO.getCartItems());
        if(error != null)
            return error;
        List<CartItem> cartItems= new LinkedList<>();
        for (CartItemDTO cartItemDTO : placedOrderDTO.getCartItems()){
            CartItem cartItem = new CartItem();
            Item item= itemRepo.findByRestaurantAndName(order.getRestaurant(),cartItemDTO.getItemName());
            cartItem.setItem(item);
            cartItem.setQuantity((short)cartItemDTO.getQuantity());
            cartItem.setParticipatedOrder(participatedOrder);
            cartItems.add(cartItem);
        }
//        participatedOrder.setParticipant();
        participatedOrder.setPrice(cartItems.stream()
                .map(cartItem -> cartItem.getQuantity()* cartItem.getItem().getPrice()).reduce((float) 0, Float::sum));
        participatedOrderRepo.save(participatedOrder);
        this.cartRepo.saveAll(cartItems);

        return "";
    }

    private ParticipatedOrder getExistingOrCreateNewPlacedOrder(RestaurantOrder order, int personId) {
        Optional<ParticipatedOrder> participatedOrderOptional=  this.participatedOrderRepo.findByRestaurantOrderAndParticipant(order, null);
        if(participatedOrderOptional.isPresent()) {
            return participatedOrderOptional.get();
        }
        System.out.println("No Existing Participated Order");
        ParticipatedOrder participatedOrder = new ParticipatedOrder();
        participatedOrder.setRestaurantOrder(order);
        participatedOrder.setParticipant(null);
        return participatedOrder;
    }
}