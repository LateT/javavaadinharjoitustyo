package com.example.application.security;

import com.example.application.data.AppUser;
import com.example.application.data.AppUserRepository;
import com.example.application.data.Role;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            AppUser admin = new AppUser();
            admin.setUsername("Admin");
            admin.setName("Administrator");
            admin.setHashedPassword(passwordEncoder.encode("admin123"));
            admin.setRoles(Set.of(Role.ADMIN, Role.SUPER, Role.USER));
            userRepository.save(admin);

            AppUser user = new AppUser();
            user.setUsername("User");
            user.setName("Peruskäyttäjä");
            user.setHashedPassword(passwordEncoder.encode("user123"));
            user.setRoles(Set.of(Role.USER));
            userRepository.save(user);
        }
    }
}
