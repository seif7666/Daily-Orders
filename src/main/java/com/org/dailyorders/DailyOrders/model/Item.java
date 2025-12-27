package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne
    private Restaurant restaurant;
    private String name;
    private float price;

    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", restaurant=" + restaurant.getName() +
                ", name='" + name + '\'' +
                ", price=" + price +
                '}';
    }
}
