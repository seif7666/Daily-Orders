package com.org.dailyorders.DailyOrders.services;

import com.org.dailyorders.DailyOrders.dto.CartItemDTO;
import com.org.dailyorders.DailyOrders.model.Item;
import com.org.dailyorders.DailyOrders.model.Restaurant;
import com.org.dailyorders.DailyOrders.repositories.ItemRepo;
import com.org.dailyorders.DailyOrders.repositories.RestaurantRepo;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepo restaurantRepo;
    private final ItemRepo itemRepo;
    public void createNewRestaurant(Restaurant restaurant){
        if(restaurantRepo.findByName(restaurant.getName()).isPresent()){
            throw new RuntimeException("Restaurant already exists!");
        }
        restaurantRepo.save(restaurant);
    }
    public Restaurant getRestaurantById(Integer id){
        return restaurantRepo.findById(id).orElseThrow();
    }

    public List<Restaurant> getAll() {
        List<Restaurant>restaurants= new LinkedList<>();
        restaurantRepo.findAll().forEach(restaurants::add);
        return restaurants;
    }

    public void checkAddedItems(Restaurant restaurant, List<CartItemDTO> cartItems) {
        List<CartItemDTO> newlyAddedItems = cartItems.stream().filter(i -> i.getPricePerItem() > 0).toList();
        if(newlyAddedItems.isEmpty()){
            return;
        }
        List<Item> items= new LinkedList<>();
        newlyAddedItems.forEach(cartItem->{
            Item item= new Item();
            item.setRestaurant(restaurant);
            item.setName(cartItem.getItemName());
            item.setPrice(cartItem.getPricePerItem());
            items.add(item);
        });
        this.itemRepo.saveAll(items);
    }
}
