package com.Master.service;

import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Master.models.RefreshToken;
import com.Master.models.Users;
import com.Master.repositories.RefreshTokenRepo;
import com.Master.repositories.UserRepository;

@Service
public class RefreshTokenService {

    @Autowired
    private RefreshTokenRepo refreshTokenRepo;

    @Autowired
    private UserRepository userRepo;


   public boolean deleteRefreshToken(String token)
   {
    Optional<RefreshToken> refreshTokenop=refreshTokenRepo.findByToken(token);
    
        if(refreshTokenop.isPresent())
        {
            refreshTokenRepo.delete(refreshTokenop.get());


            return true;
        }
        return false;
   }

   public RefreshToken saveRefToken(String username,String token)
   {
         Users users = userRepo.findByUsername(username)

            .orElseThrow(() -> new RuntimeException("Users not found"));

        RefreshToken ref = new RefreshToken();
        ref.setUser(users);
        ref.setToken(token);
        ref.setCreatedAt(Instant.now());
        ref.setExpiresAt(Instant.now().plusSeconds(60*60*24*7));

        return refreshTokenRepo.save(ref);
   }

   public Optional<RefreshToken> findByToken(String token)
   {
    return refreshTokenRepo.findByToken(token);
   }

   public boolean isExpired(RefreshToken token)
   {
    return token.getExpiresAt().isBefore(Instant.now());
   }

   public void deleteIfExpired(RefreshToken token)
   {
    if(isExpired(token))
    {
        refreshTokenRepo.delete(token);
    }
   }

    
}