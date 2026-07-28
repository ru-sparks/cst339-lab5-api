package com.sparkco.lab2_api.features.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

class UserRegistrationControllerTest {

    @Test
    void registerUser_redirectsToLoginPageOnSuccess() {
        UserService userService = mock(UserService.class);
        UserRegistrationController controller = new UserRegistrationController(userService);
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        given(userService.registerUser(any(User.class))).willAnswer(invocation -> invocation.getArgument(0));

        String view = controller.registerUser(
                new UserRegistrationDTO("newuser", "secret", "USER"),
                redirectAttributes);

        assertEquals("redirect:/login", view);
        assertTrue(redirectAttributes.getFlashAttributes().containsKey("success"));
        assertEquals("Registration complete. Please sign in.", redirectAttributes.getFlashAttributes().get("success"));
    }
}
