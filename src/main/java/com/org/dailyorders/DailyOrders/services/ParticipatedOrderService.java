package com.org.dailyorders.DailyOrders.services;

import com.org.dailyorders.DailyOrders.OrderException;
import com.org.dailyorders.DailyOrders.controller.ReceivedPlacedOrder;
import com.org.dailyorders.DailyOrders.dto.CartItemDTO;
import com.org.dailyorders.DailyOrders.dto.ItemAggregateDTO;
import com.org.dailyorders.DailyOrders.dto.PlacedOrderDTO;
import com.org.dailyorders.DailyOrders.model.*;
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


    public PlacedOrderDTO retrieveRestaurantItems(Person person, int orderId) {
        RestaurantOrder order = orderRepository.findById(orderId).get();
        PlacedOrderDTO participatedOrder = PlacedOrderDTO.builder().orderID(orderId).build();
        participatedOrder.setCartItems(new HashMap<>());
        Optional<ParticipatedOrder> participatedOrderOptional = this.participatedOrderRepo.findByRestaurantOrderAndParticipant(order, person);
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
    @Transactional(rollbackFor=Exception.class)
    public String  placeOrder(ReceivedPlacedOrder placedOrderDTO, Person person) {
        RestaurantOrder order = orderRepository.findById(placedOrderDTO.getOrderID()).get();
        ParticipatedOrder participatedOrder= getExistingOrCreateNewPlacedOrder(order,person);
        String error=restaurantService.checkAddedItems(order.getRestaurant(),placedOrderDTO.getCartItems());
        if(error != null)
            return error;
        List<CartItem> cartItems= new LinkedList<>();
        for (CartItemDTO cartItemDTO : placedOrderDTO.getCartItems()){
            Item item= itemRepo.findByRestaurantAndName(order.getRestaurant(),cartItemDTO.getItemName());
            CartItem cartItem = this.cartRepo.findByParticipatedOrderAndItem(participatedOrder,item).orElse(new CartItem());
            cartItem.setItem(item);
            cartItem.setQuantity((short)cartItemDTO.getQuantity());
            cartItem.setParticipatedOrder(participatedOrder);
            cartItems.add(cartItem);
        }
        participatedOrder.setPrice(cartItems.stream()
                .map(cartItem -> cartItem.getQuantity()* cartItem.getItem().getPrice()).reduce((float) 0, Float::sum));
        participatedOrderRepo.save(participatedOrder);
        this.cartRepo.saveAll(cartItems);
        return "";
    }

    private ParticipatedOrder getExistingOrCreateNewPlacedOrder(RestaurantOrder order, Person person) {
        Optional<ParticipatedOrder> participatedOrderOptional=  this.participatedOrderRepo.findByRestaurantOrderAndParticipant(order, person);
        if(participatedOrderOptional.isPresent()) {
            return participatedOrderOptional.get();
        }
        ParticipatedOrder participatedOrder = new ParticipatedOrder();
        participatedOrder.setRestaurantOrder(order);
        participatedOrder.setParticipant(person);
        return this.participatedOrderRepo.save(participatedOrder);
    }



    public List<ParticipatedOrder> getAllParticipantOrdersForOrder(RestaurantOrder order) {
        List<ParticipatedOrder> participatedOrders=this.participatedOrderRepo.findByRestaurantOrder(order);
        participatedOrders.forEach(o ->o.setCartItems(o.getCartItems().stream().filter(item->item.getQuantity()!=0).toList()));
        return participatedOrders;
    }

    public List<ItemAggregateDTO> getCombinedItemsForOrder(RestaurantOrder order) {
        return this.participatedOrderRepo.getAggregatedItemsForOrder(order.getOrderID());
    }

    public void settleOrder(int orderId) {
        ParticipatedOrder order= this.participatedOrderRepo.findById(orderId).get();
        order.setSettled(true);
        this.participatedOrderRepo.save(order);
    }
}