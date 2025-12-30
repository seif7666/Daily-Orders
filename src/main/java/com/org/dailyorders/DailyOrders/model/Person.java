package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Observable;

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

    @Override
    public boolean equals(Object p2){
        if(p2 instanceof Person)
            return this.ID == ((Person) p2).getID();
        return false;
    }
}
