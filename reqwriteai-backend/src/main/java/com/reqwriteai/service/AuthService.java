package com.reqwriteai.service;

import com.reqwriteai.audit.AuditLogService;
import com.reqwriteai.dto.auth.AuthResponse;
import com.reqwriteai.dto.auth.LoginRequest;
import com.reqwriteai.dto.auth.RegisterRequest;
import com.reqwriteai.entity.User;
import com.reqwriteai.exception.EmailAlreadyExistsException;
import com.reqwriteai.repository.UserRepository;
import com.reqwriteai.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final AuditLogService auditLogService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Email daha önce alınmış mı?
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        // Kullanıcıyı oluştur
        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(User.Role.ANALYST) // Varsayılan rol
                .isActive(true)
                .build();

        user = userRepository.save(user);
        log.info("Yeni kullanıcı kaydedildi: {}", user.getEmail());

        // Token üret
        String accessToken = tokenProvider.generateAccessToken(user.getEmail());
        String refreshToken = tokenProvider.generateRefreshToken(user.getEmail());

        // Audit log — saveAndFlush ile önce DB'ye yaz, sonra async log
        userRepository.flush();
        auditLogService.log(user, "USER_REGISTERED", "USER", user.getId(), null);

        return AuthResponse.of(accessToken, refreshToken, user);

    }

    public AuthResponse login(LoginRequest request) {
        // Kullanıcı kimlik doğrulama
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = (User) authentication.getPrincipal();

        String accessToken = tokenProvider.generateAccessToken(user.getEmail());
        String refreshToken = tokenProvider.generateRefreshToken(user.getEmail());

        log.info("Kullanıcı giriş yaptı: {}", user.getEmail());
        auditLogService.log(user, "USER_LOGIN", "USER", user.getId(), null);

        return AuthResponse.of(accessToken, refreshToken, user);
    }

    public AuthResponse refreshToken(String refreshToken) {
        if (!tokenProvider.validateToken(refreshToken)) {
            throw new RuntimeException("Geçersiz refresh token");
        }
        String email = tokenProvider.getEmailFromToken(refreshToken);
        String newAccessToken = tokenProvider.generateAccessToken(email);
        String newRefreshToken = tokenProvider.generateRefreshToken(email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        return AuthResponse.of(newAccessToken, newRefreshToken, user);
    }
}
