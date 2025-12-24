package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int ID;
    @Column(unique = true)
    private String name;
    private String phone;
    @Column(nullable = true)
    private String anotherPhone;

    @OneToMany
    private List<Order> orders;
    @OneToMany(mappedBy = "restaurant")
    private List<Item> items;
}
