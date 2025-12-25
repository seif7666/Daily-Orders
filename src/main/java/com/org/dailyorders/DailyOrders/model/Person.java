package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int ID;
    @Column(unique = true)
    private String userName;
    private String name;
    private String token;
    @OneToMany(mappedBy = "createdBy")
    private List<RestaurantOrder> restaurantOrders;
    @OneToMany(mappedBy = "participant")
    private List<ParticipatedOrder> participatedOrders;
}
