package com.Master.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Master.models.Users;
import com.Master.models.UserAlreadyExistsException;
import com.Master.models.UserNotFoundException;
import com.Master.repositories.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userrepo;

    public Users registerUser(Users users){
        Optional<Users> existingUser=userrepo.findByEmailIgnoreCase(users.getEmail());
        if(existingUser.isPresent()){
            throw new UserAlreadyExistsException("Email Already Exists");
        }
        return userrepo.save(users);
    }

  public Users getByEmail(String email) {
    return userrepo.findByEmailIgnoreCase(email.trim().toLowerCase())
        .orElseThrow(() -> new UserNotFoundException("Users with email " + email + " not found"));
}

  public Users findByUsername(String username) {
      return userrepo.findByUsername(username)
          .orElseThrow(() -> new UserNotFoundException("User not found"));
  }

public Users findById(Long id) {
    return userrepo.findById(id)
            .orElseThrow(() -> new UserNotFoundException("Users with ID " + id + " not found"));
}
public List<Users> searchUsersByUsername(String usernamePart) {
    return userrepo.findByUsernameContainingIgnoreCase(usernamePart);
}

}   
