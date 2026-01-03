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


    public ParticipatedOrder retreiveParticipantOrder(Person person, int orderId) {
        RestaurantOrder order = orderRepository.findById(orderId).get();
        Optional<ParticipatedOrder> participatedOrderOptional = this.participatedOrderRepo.findByRestaurantOrderAndParticipant(order, person);
        if (participatedOrderOptional.isPresent())
            return participatedOrderOptional.get();
        ParticipatedOrder participatedOrder= new ParticipatedOrder();
        participatedOrder.setRestaurantOrder(order);
        participatedOrder.setParticipant(person);
        participatedOrder.setCartItems(new  ArrayList<>());
        participatedOrderRepo.save(participatedOrder);
        return participatedOrder;
    }

    private void fillCartItemWithPersistentValues(PlacedOrderDTO dto, ParticipatedOrder participatedOrder1) {
        for (CartItem item : participatedOrder1.getCartItems()) {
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
    @Transactional(rollbackFor = Exception.class)
    public String placeOrder(ReceivedPlacedOrder placedOrderDTO, Person person) {
        System.out.println("placedOrderDTO:"+placedOrderDTO);
        ParticipatedOrder participatedOrder = this.participatedOrderRepo.findById(placedOrderDTO.getOrderID()).get();
        Restaurant restaurant= participatedOrder.getRestaurantOrder().getRestaurant();
        String error = restaurantService.checkAddedItems(restaurant, placedOrderDTO.getCartItems());
        if (error != null)
            return error;
        List<CartItem> cartItems = new LinkedList<>();
        for (CartItemDTO cartItemDTO : placedOrderDTO.getCartItems()) {
            Item item = itemRepo.findByRestaurantAndName(restaurant, cartItemDTO.getItemName());
            CartItem cartItem = this.cartRepo.findByParticipatedOrderAndItem(participatedOrder, item).orElse(new CartItem());
            cartItem.setItem(item);
            cartItem.setQuantity((short) cartItemDTO.getQuantity());
            cartItem.setParticipatedOrder(participatedOrder);
            cartItems.add(cartItem);
        }
        participatedOrder.setPrice(getNewPrice(participatedOrder));
        participatedOrderRepo.save(participatedOrder);
        this.cartRepo.saveAll(cartItems);
        return "";
    }
    private float getNewPrice(ParticipatedOrder participatedOrder) {
        return participatedOrder.getCartItems().stream()
                .map(cartItem -> cartItem.getQuantity() * cartItem.getItem().getPrice()).reduce((float) 0, Float::sum);
    }

    private ParticipatedOrder getExistingOrCreateNewPlacedOrder(RestaurantOrder order, Person person) {
        Optional<ParticipatedOrder> participatedOrderOptional = this.participatedOrderRepo.findByRestaurantOrderAndParticipant(order, person);
        if (participatedOrderOptional.isPresent()) {
            return participatedOrderOptional.get();
        }
        ParticipatedOrder participatedOrder = new ParticipatedOrder();
        participatedOrder.setRestaurantOrder(order);
        participatedOrder.setParticipant(person);
        return this.participatedOrderRepo.save(participatedOrder);
    }


    public List<ParticipatedOrder> getAllParticipantOrdersForOrder(RestaurantOrder order) {
        List<ParticipatedOrder> participatedOrders = this.participatedOrderRepo.findByRestaurantOrder(order);
        participatedOrders.forEach(o -> o.setCartItems(o.getCartItems().stream().filter(item -> item.getQuantity() != 0).toList()));
        return participatedOrders;
    }

    public List<ItemAggregateDTO> getCombinedItemsForOrder(RestaurantOrder order) {
        return this.participatedOrderRepo.getAggregatedItemsForOrder(order.getOrderID());
    }

    public void settleOrder(int orderId) {
        ParticipatedOrder order = this.participatedOrderRepo.findById(orderId).get();
        order.setSettled(true);
        this.participatedOrderRepo.save(order);
    }

    public List<CartItem> fillCartItems(ParticipatedOrder participatedOrder) {
        List<Item> restaurantItems= this.itemRepo.findByRestaurant(participatedOrder.getRestaurantOrder().getRestaurant());
        List<CartItem> cartItems= new LinkedList<>();
        if(participatedOrder.getCartItems()!= null)
            cartItems.addAll(participatedOrder.getCartItems());
        for(Item item : restaurantItems){
            boolean itemFound= checkItemExistence(item,cartItems);
            if(itemFound)
                continue;
            CartItem item1 = new CartItem();
            item1.setItem(item);
            cartItems.add(item1);
        }
        return cartItems;
    }

    private boolean checkItemExistence(Item item, List<CartItem> cartItems) {;
        for (CartItem cartItem : cartItems) {
            System.out.println(cartItem);
            if(cartItem.getItem().equals(item))
                return true;
        }
        return false;
    }

    @Transactional
    public void updateItemPrice(int id, float price) {
        Item item= this.itemRepo.findById(id).get();
        item.setPrice(price);
        this.itemRepo.save(item);
        updateOpenedOrdersContainingItem(item);
    }

    private void updateOpenedOrdersContainingItem(Item item) {
        List<ParticipatedOrder> participatedOrders= this.participatedOrderRepo.getAllOrdersUsingTheItemAndOpened(item.getId());
        for (ParticipatedOrder participatedOrder : participatedOrders) {
            participatedOrder.setPrice(this.getNewPrice(participatedOrder));
        }
        this.participatedOrderRepo.saveAll(participatedOrders);
    }
}