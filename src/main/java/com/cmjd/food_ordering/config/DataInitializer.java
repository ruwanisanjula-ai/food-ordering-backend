package com.cmjd.food_ordering.config;

import com.cmjd.food_ordering.entity.Cart;
import com.cmjd.food_ordering.entity.User;
import com.cmjd.food_ordering.enums.Role;
import com.cmjd.food_ordering.repository.CartRepository;
import com.cmjd.food_ordering.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Slf4j
public class DataInitializer {

    @Bean
    CommandLineRunner createDefaultAdmin(UserRepository userRepository,
                                         CartRepository cartRepository,
                                         PasswordEncoder encoder) {
        return args -> {
            if (!userRepository.existsByEmail("admin@food.com")) {
                User admin = userRepository.save(User.builder()
                        .name("Admin")
                        .email("admin@food.com")
                        .password(encoder.encode("Admin@123"))
                        .role(Role.ADMIN)
                        .build());
                cartRepository.save(Cart.builder().user(admin).build());
                log.info("Default admin created: admin@food.com");
            }
        };
    }
}
