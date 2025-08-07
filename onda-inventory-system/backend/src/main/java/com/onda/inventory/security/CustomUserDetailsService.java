package com.onda.inventory.security;

import com.onda.inventory.entity.User;
import com.onda.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        if (!user.getIsActive()) {
            throw new UsernameNotFoundException("User account is disabled: " + username);
        }
        
        // Debug logging
        System.out.println("DEBUG: Loading user: " + username);
        System.out.println("DEBUG: Password hash from DB: " + user.getPasswordHash());
        System.out.println("DEBUG: User is active: " + user.getIsActive());
        
        return new CustomUserDetails(user);
    }
}
