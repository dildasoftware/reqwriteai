package com.reqwriteai.service;

import com.reqwriteai.dto.auth.LoginRequest;
import com.reqwriteai.dto.auth.RegisterRequest;
import com.reqwriteai.entity.User;
import com.reqwriteai.exception.EmailAlreadyExistsException;
import com.reqwriteai.repository.UserRepository;
import com.reqwriteai.security.JwtTokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Auth Service Testleri")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenProvider tokenProvider;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private com.reqwriteai.audit.AuditLogService auditLogService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Geçerli bilgilerle kayıt başarılı olmalı")
    void register_withValidData_shouldSucceed() {
        RegisterRequest request = new RegisterRequest("Dilara Test", "dilara@test.com", "Test1234!");

        when(userRepository.existsByEmail("dilara@test.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return u;
        });
        when(tokenProvider.generateAccessToken(anyString())).thenReturn("access_token");
        when(tokenProvider.generateRefreshToken(anyString())).thenReturn("refresh_token");
        doNothing().when(auditLogService).log(any(), anyString(), anyString(), any(), any());

        var result = authService.register(request);

        assertThat(result).isNotNull();
        assertThat(result.email()).isEqualTo("dilara@test.com");
        assertThat(result.accessToken()).isEqualTo("access_token");
        assertThat(result.role()).isEqualTo("ANALYST");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Daha önce kayıtlı email ile kayıt hata fırlatmalı")
    void register_withDuplicateEmail_shouldThrowException() {
        RegisterRequest request = new RegisterRequest("Test User", "existing@test.com", "Test1234!");

        when(userRepository.existsByEmail("existing@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("existing@test.com");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Geçerli bilgilerle giriş token döndürmeli")
    void login_withValidCredentials_shouldReturnToken() {
        LoginRequest request = new LoginRequest("dilara@test.com", "Test1234!");
        User mockUser = User.builder()
                .email("dilara@test.com")
                .fullName("Dilara Test")
                .role(User.Role.ANALYST)
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(mockUser, null, mockUser.getAuthorities()));
        when(tokenProvider.generateAccessToken(anyString())).thenReturn("access_token");
        when(tokenProvider.generateRefreshToken(anyString())).thenReturn("refresh_token");
        doNothing().when(auditLogService).log(any(), anyString(), anyString(), any(), any());

        var result = authService.login(request);

        assertThat(result.email()).isEqualTo("dilara@test.com");
        assertThat(result.tokenType()).isEqualTo("Bearer");
    }
}
