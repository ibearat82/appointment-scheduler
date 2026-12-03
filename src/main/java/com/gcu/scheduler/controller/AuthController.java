package com.gcu.scheduler.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gcu.scheduler.dto.RegistrationForm;
import com.gcu.scheduler.exception.DuplicateEmailException;
import com.gcu.scheduler.service.UserService;

import jakarta.validation.Valid;

/**
 * Login and patient registration pages. The login POST itself is handled by Spring Security.
 */
@Controller
public class AuthController {

    /** Registers new patient accounts. */
    private final UserService userService;

    /**
     * Creates the controller with the user service (constructor injection).
     *
     * @param userService user service (injected)
     */
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Shows the login page; Spring Security handles the form POST.
     *
     * @return the login view
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Shows the empty registration form.
     *
     * @param model view model
     * @return the register view
     */
    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "register";
    }

    /**
     * Validates the form and creates a patient account.
     *
     * @param form     submitted registration form
     * @param result   validation results
     * @param redirect flash attributes for the login page
     * @return the login page on success, or the form again with errors
     */
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult result,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.registerPatient(form);
        } catch (DuplicateEmailException e) {
            result.rejectValue("email", "duplicate", e.getMessage());
            return "register";
        }
        redirect.addFlashAttribute("success", "Account created. Please log in.");
        return "redirect:/login";
    }
}
