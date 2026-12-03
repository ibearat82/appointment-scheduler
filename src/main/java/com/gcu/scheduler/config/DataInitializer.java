package com.gcu.scheduler.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gcu.scheduler.model.Role;
import com.gcu.scheduler.model.User;
import com.gcu.scheduler.repository.UserRepository;

/**
 * Makes sure an office-staff (admin) account exists at startup so the admin
 * pages can be reached on a fresh database. Credentials come from
 * application.properties / environment variables.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    /** Logger for the one-time admin creation message. */
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    /** Office phone number stored on the default admin account. */
    private static final String DEFAULT_ADMIN_PHONE = "602-555-0100";

    /** User DAO used to check for and save the admin account. */
    private final UserRepository userRepository;
    /** Hashes the default admin password with BCrypt. */
    private final PasswordEncoder passwordEncoder;
    /** Default admin email (property app.admin.email). */
    private final String adminEmail;
    /** Default admin password (property app.admin.password). */
    private final String adminPassword;

    /**
     * Creates the initializer with the user DAO, the password encoder, and the default admin login.
     *
     * @param userRepository  user DAO (injected)
     * @param passwordEncoder BCrypt encoder (injected)
     * @param adminEmail      default admin email (app.admin.email)
     * @param adminPassword   default admin password (app.admin.password)
     */
    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           @Value("${app.admin.email}") String adminEmail,
                           @Value("${app.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    /**
     * Runs once at startup and creates the default office-staff account if the database has no admin.
     *
     * @param args command-line arguments (not used)
     */
    @Override
    public void run(String... args) {
        if (userRepository.countByRole(Role.ADMIN) > 0) {
            return;
        }
        User admin = new User();
        admin.setFirstName("Office");
        admin.setLastName("Admin");
        admin.setEmail(adminEmail);
        admin.setPhone(DEFAULT_ADMIN_PHONE);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
        log.info("Created default admin account {}", adminEmail);
    }
}
