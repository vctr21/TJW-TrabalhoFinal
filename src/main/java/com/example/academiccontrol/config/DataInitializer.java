package com.example.academiccontrol.config;

import com.example.academiccontrol.entities.Role;
import com.example.academiccontrol.security.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataInitializer.class);

    private final UserService userService;

    @Value("${app.seed.admin.username}")
    private String adminUsername;

    @Value("${app.seed.admin.password}")
    private String adminPassword;

    @Value("${app.seed.secretaria.username}")
    private String secretariaUsername;

    @Value("${app.seed.secretaria.password}")
    private String secretariaPassword;

    public DataInitializer(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        userService.createUserIfNotExists(adminUsername, adminPassword, Role.ADMIN);
        userService.createUserIfNotExists(secretariaUsername, secretariaPassword, Role.SECRETARIA);
        LOGGER.info("Default users ensured: {}, {}", adminUsername, secretariaUsername);
    }
}
