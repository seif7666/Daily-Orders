package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    @ManyToOne
    private ParticipatedOrder participatedOrder;
    @ManyToOne
    private Item item;
    private short quantity;

    @Override
    public String toString() {
        return "CartItem{" +
                "id=" + id +
//                ", participatedOrder=" + participatedOrder +
                ", item=" + item +
                ", quantity=" + quantity +
                '}';
    }
}
