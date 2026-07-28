package com.sparkco.lab2_api.features.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ChangePasswordController {

    private final UserService userService;

    public ChangePasswordController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model) {
        model.addAttribute("changePasswordForm", new ChangePasswordForm());
        return "change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@ModelAttribute("changePasswordForm") ChangePasswordForm form,
            RedirectAttributes redirectAttributes) {
        if (form.password() == null || form.password().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "A new password is required.");
            return "redirect:/change-password";
        }

        if (!form.password().equals(form.confirmPassword())) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match.");
            return "redirect:/change-password";
        }

        userService.changePassword(form.password());
        redirectAttributes.addFlashAttribute("success", "Password changed successfully. Please sign in.");
        return "redirect:/login";
    }
}
