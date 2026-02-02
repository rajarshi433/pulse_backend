package com.pulse.security.service;

import com.pulse.model.entity.common.User;
import com.pulse.repository.common.GlobalUserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService {

    private final GlobalUserRepository globalUserRepository;

    public CustomUserDetailsService(GlobalUserRepository globalUserRepository) {
        this.globalUserRepository = globalUserRepository;
    }

    public User loadUserById(Long userId) throws UsernameNotFoundException {

        User user = globalUserRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return user;
    }
}
