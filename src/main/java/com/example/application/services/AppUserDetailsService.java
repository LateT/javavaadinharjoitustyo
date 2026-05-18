package com.example.application.services;

import com.example.application.data.AppUser;
import com.example.application.data.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public AppUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Käyttäjää ei löydy: " + username));

        String[] roles = user.getRoles().stream()
                .map(Enum::name)
                .toArray(String[]::new);

        return User.withUsername(user.getUsername())
                .password(user.getHashedPassword())
                .roles(roles)
                .build();
    }
}
