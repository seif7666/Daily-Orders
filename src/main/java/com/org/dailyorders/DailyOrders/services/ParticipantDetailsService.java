package com.org.dailyorders.DailyOrders.services;

import com.org.dailyorders.DailyOrders.dto.PersonDetails;
import com.org.dailyorders.DailyOrders.model.Person;
import com.org.dailyorders.DailyOrders.repositories.PersonRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ParticipantDetailsService implements UserDetailsService {

    private final PersonRepo personRepo;
    private final ApplicationContext applicationContext;

    @Override
    public PersonDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Person> person = personRepo.findByUserName(username);
        return retrievePersonFromOptional(username, person);
    }

    private PersonDetails retrievePersonFromOptional(String username, Optional<Person> person) {
        if (person.isPresent()) {
            return new PersonDetails(person.get());
        }
        System.out.println("Throwing exception");
        throw new UsernameNotFoundException(username);
    }

    public UserDetails loadUserByJWT(String authorizationToken) {
        Optional<Person> person = personRepo.findByToken(authorizationToken);
        return retrievePersonFromOptional(authorizationToken, person);
    }

    public String signUp(String  userName, String fullName) {
        Person person = new Person();
        person.setUserName(userName);
        person.setName(fullName);
        try{
            this.personRepo.save(person);
        }catch (Exception e){
            System.out.println(e.getMessage());
            return e.getMessage();
        }
        return null;
    }
    @Transactional
    public String login(String userName) {
        System.out.println("Username is " + userName);
        AuthenticationProvider provider= this.applicationContext.getBean(AuthenticationProvider.class);
        Authentication authentication= new UsernamePasswordAuthenticationToken(userName, userName);
        try {
            authentication = provider.authenticate(authentication);
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
        if(!authentication.isAuthenticated())
            return  null;
        System.out.println("Authenticated");
        PersonDetails userDetails= (PersonDetails) (this.loadUserByUsername(userName));
        Person principle =  userDetails.getPerson();
        System.out.println(principle);
        principle= this.personRepo.findById(principle.getID()).get();
        String token= this.generateJWT(principle);
        principle.setToken(token);
        this.personRepo.save(principle);
        return token;
    }

    private String generateJWT(Person principle) {
        return Base64.getEncoder().encodeToString(principle.getUserName().getBytes());
    }
}
