package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.model.Person;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonRepo extends CrudRepository<Person,Integer> {
}
