package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private ParticipatedOrder participatedOrder;
    @OneToOne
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
