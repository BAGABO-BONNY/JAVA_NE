package com.spring.JavaT.auth;

import com.spring.JavaT.auth.dto.LoginRequest;
import com.spring.JavaT.auth.dto.RegisterRequest;
import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.customer.CustomerService;
import com.spring.JavaT.exception.BusinessException;
import com.spring.JavaT.notification.EmailService;
import com.spring.JavaT.user.Role;
import com.spring.JavaT.user.User;
import com.spring.JavaT.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceVerificationTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthMapper authMapper;
    @Mock private CustomerService customerService;
    @Mock private EmailVerificationTokenRepository emailVerificationTokenRepository;
    @Mock private EmailService emailService;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks private AuthService authService;

    @Test
    void register_setsPendingAndSendsVerificationEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("new@test.com");
        req.setUsername("newuser");
        req.setPassword("Secret@123");
        req.setNationalId("1199880077777777");
        req.setAddress("Kigali");

        User user = User.builder().email("new@test.com").firstName("New").build();
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByUsername(any())).thenReturn(false);
        when(customerService.existsByNationalIdOrEmail(any(), any())).thenReturn(false);
        when(authMapper.toUser(req)).thenReturn(user);
        when(passwordEncoder.encode(any())).thenReturn("hash");
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = authService.register(req);

        assertEquals(EntityStatus.PENDING.name(), result.getStatus());
        assertEquals("new@test.com", result.getEmail());
        verify(emailVerificationTokenRepository).save(any());
        verify(emailService).sendVerificationEmail(eq("new@test.com"), eq("New"), any());
    }

    @Test
    void login_blocksUnverifiedUser() {
        User pending = User.builder().email("new@test.com").role(Role.CUSTOMER).build();
        pending.setStatus(EntityStatus.PENDING);

        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByEmail("new@test.com")).thenReturn(Optional.of(pending));

        LoginRequest req = new LoginRequest();
        req.setEmail("new@test.com");
        req.setPassword("Secret@123");

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(req));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("EMAIL_NOT_VERIFIED", ex.getErrorCode());
    }
}
