package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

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
    @OneToMany(mappedBy = "item")
    private List<CartItem> cartItems;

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
