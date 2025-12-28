package com.org.dailyorders.DailyOrders.repositories;

import com.org.dailyorders.DailyOrders.model.Person;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonRepo extends CrudRepository<Person,Integer> {
    Optional<Person> findByUserName(String username);
    Optional<Person> findByToken(String token);
}
