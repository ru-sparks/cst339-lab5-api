package com.sparkco.lab2_api.features.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserRegistrationController {

    private final UserService userService;

    public UserRegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDTO("", "", "USER"));
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") UserRegistrationDTO registration,
            RedirectAttributes redirectAttributes) {
        if (registration.username() == null || registration.username().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Username is required.");
            return "redirect:/register";
        }

        User user = new User();
        user.setUsername(registration.username());
        user.setPassword(registration.password());
        user.setEnabled(true);
        user.setPasswordChangeRequired(true);
        user.setRole(registration.role() == null || registration.role().isBlank() ? "USER" : registration.role());

        userService.registerUser(user);
        redirectAttributes.addFlashAttribute("success", "Registration complete. Please sign in.");
        return "redirect:/login";
    }
}
