package com.org.dailyorders.DailyOrders.dto;

import com.org.dailyorders.DailyOrders.model.Person;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.jspecify.annotations.Nullable;
import org.springframework.security.config.core.GrantedAuthorityDefaults;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Data
@AllArgsConstructor
public class PersonDetails implements UserDetails {
    private Person person;
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("user"));
    }

    @Override
    public @Nullable String getPassword() {
        return getUsername();
    }

    @Override
    public String getUsername() {
        return person.getUserName();
    }

    @Override
    public String toString() {
        return "PersonDetails{" +
                "person=" + person.getName() +
                '}';
    }
}
