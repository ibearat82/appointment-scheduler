package com.gcu.scheduler.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gcu.scheduler.dto.ProfileForm;
import com.gcu.scheduler.dto.RegistrationForm;
import com.gcu.scheduler.exception.DuplicateEmailException;
import com.gcu.scheduler.exception.ResourceNotFoundException;
import com.gcu.scheduler.model.Role;
import com.gcu.scheduler.model.User;
import com.gcu.scheduler.repository.UserRepository;

/**
 * Business service for user accounts: registration, profile updates, and
 * loading users for Spring Security authentication.
 */
@Service
public class UserService implements UserDetailsService {

    /** User DAO. */
    private final UserRepository userRepository;
    /** Hashes and checks passwords with BCrypt. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates the service with the user DAO and password encoder (constructor injection).
     *
     * @param userRepository  user DAO (injected)
     * @param passwordEncoder BCrypt encoder (injected)
     */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Loads a user by email for Spring Security form login.
     *
     * @param email the email entered on the login page
     * @return Spring Security user details with the user's role
     * @throws UsernameNotFoundException if no account uses the email
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No account for " + email));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }

    /**
     * Creates a new patient account with a BCrypt-hashed password.
     *
     * @param form validated registration form
     * @return the saved user
     * @throws DuplicateEmailException if the email is already registered
     */
    @Transactional
    public User registerPatient(RegistrationForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }
        User user = new User();
        user.setFirstName(form.getFirstName().trim());
        user.setLastName(form.getLastName().trim());
        user.setEmail(email);
        user.setPhone(form.getPhone().trim());
        user.setDateOfBirth(form.getDateOfBirth());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.PATIENT);
        return userRepository.save(user);
    }

    /**
     * Loads the logged-in user's account.
     *
     * @param email the logged-in user's email
     * @return the user
     * @throws ResourceNotFoundException if the user does not exist
     */
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    /**
     * Builds a profile form pre-filled with the user's current details.
     *
     * @param user the user
     * @return a filled profile form
     */
    public ProfileForm toProfileForm(User user) {
        ProfileForm form = new ProfileForm();
        form.setFirstName(user.getFirstName());
        form.setLastName(user.getLastName());
        form.setPhone(user.getPhone());
        form.setDateOfBirth(user.getDateOfBirth());
        return form;
    }

    /**
     * Updates the logged-in user's name, phone, and date of birth.
     *
     * @param email the logged-in user's email
     * @param form  validated profile form
     * @return the updated user
     */
    @Transactional
    public User updateProfile(String email, ProfileForm form) {
        User user = findByEmail(email);
        user.setFirstName(form.getFirstName().trim());
        user.setLastName(form.getLastName().trim());
        user.setPhone(form.getPhone().trim());
        user.setDateOfBirth(form.getDateOfBirth());
        return userRepository.save(user);
    }

    /**
     * Counts patient accounts for the admin dashboard.
     *
     * @return number of patient accounts (admin dashboard)
     */
    @Transactional(readOnly = true)
    public long countPatients() {
        return userRepository.countByRole(Role.PATIENT);
    }
}
