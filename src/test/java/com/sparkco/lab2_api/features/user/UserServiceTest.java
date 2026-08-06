package com.sparkco.lab2_api.features.user;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Lab 5 Branch 8: password updates target the named user only.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void changePassword_updatesNamedUserAndClearsFlag() {
        User alice = new User();
        alice.setUsername("alice");
        alice.setPassword("old-password");
        alice.setPasswordChangeRequired(true);

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User updatedUser = userService.changePassword("alice", "new-password");

        assertEquals("new-password", updatedUser.getPassword());
        assertFalse(updatedUser.isPasswordChangeRequired());
        verify(userRepository).findByUsername("alice");
        verify(userRepository).save(alice);
    }
}
