package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data

public class RestaurantOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int orderID;
    @ManyToOne(fetch = FetchType.LAZY)
    private Person createdBy;
    @ManyToOne(fetch = FetchType.EAGER)
    private Restaurant restaurant;
    @OneToMany(mappedBy = "restaurantOrder", cascade = CascadeType.ALL)
    private List<ParticipatedOrder> participatedOrders;
    private String status;
    private LocalDate orderDate;

    public boolean isClosed(){
        return this.status.equals(OrderStatus.CLOSED.toString());
    }

    @Override
    public String toString() {
        return "RestaurantOrder{" +
                "status='" + status + '\'' +
                ", orderID=" + orderID +
                ", restaurant=" + restaurant.getName() +
                '}';
    }
}
