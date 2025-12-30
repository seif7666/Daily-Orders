package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class ParticipatedOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private Person participant;
    @ManyToOne(fetch = FetchType.LAZY)
    private RestaurantOrder restaurantOrder;
    private boolean settled;
    private float price;
    @OneToMany(mappedBy = "participatedOrder", fetch =  FetchType.EAGER, cascade =   CascadeType.ALL)
    private List<CartItem> cartItems;



    @Override
    public String toString() {
        return "ParticipatedOrder{" +
                "id=" + id +
                ", restaurantOrder=" + restaurantOrder.getOrderID() +
                ", settled=" + settled +
                ", price=" + price +
                ", cartItems=" + cartItems +
                '}';
    }
}
