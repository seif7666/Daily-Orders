package com.org.dailyorders.DailyOrders.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int orderID;
    @ManyToOne(fetch = FetchType.LAZY)
    private Person createdBy;
    @ManyToOne(fetch = FetchType.LAZY)
    private Restaurant restaurant;
    @OneToMany(mappedBy = "order")
    private List<ParticipatedOrder> participatedOrders;
}
