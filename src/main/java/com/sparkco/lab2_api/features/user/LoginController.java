package com.sparkco.lab2_api.features.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("loginForm") LoginForm loginForm, RedirectAttributes redirectAttributes) {
        if (loginForm.username() == null || loginForm.username().isBlank() || loginForm.password() == null
                || loginForm.password().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Both username and password are required.");
            return "redirect:/login";
        }

        try {
            User user = userService.findByUsername(loginForm.username());
            if (!user.isEnabled()) {
                redirectAttributes.addFlashAttribute("error", "This account is disabled.");
                return "redirect:/login";
            }

            if (!loginForm.password().equals(user.getPassword())) {
                redirectAttributes.addFlashAttribute("error", "Invalid username or password.");
                return "redirect:/login";
            }

            redirectAttributes.addFlashAttribute("success", "Login successful for " + loginForm.username() + ".");
            if (user.isPasswordChangeRequired()) {
                return "redirect:/change-password";
            }
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", "Invalid username or password.");
            return "redirect:/login";
        }
    }

    public record LoginForm(String username, String password) {
        public LoginForm() {
            this(null, null);
        }
    }
}
