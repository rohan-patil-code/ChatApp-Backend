package com.Master.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.User;
import com.Master.models.Users;
import com.Master.repositories.UserRepository;

@Service
public class Myappservicee implements UserDetailsService {

    @Autowired
    private UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<Users> users = repository.findByUsername(username);

        if(users.isPresent()){
            var userObj = users.get();
            return User.builder()
                        .username(userObj.getUsername())
                        .password(userObj.getPassword())
                        .build();
        }
        else{
            throw new UsernameNotFoundException(username);
        }
         
    }

    public Users createUser(Users users)
    {
            return repository.save(users);
    }



}