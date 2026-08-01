package com.taskmaster.service;

import com.taskmaster.dto.AuthRequest;
import com.taskmaster.dto.AuthResponse;
import com.taskmaster.dto.RegisterRequest;
import com.taskmaster.dto.UserDTO;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.model.User;
import com.taskmaster.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final UserService userService;

    public AuthResponse register(RegisterRequest request) {
        UserDTO userDTO = userService.registerUser(
                request.getEmail(),
                request.getPassword(),
                request.getFirstName(),
                request.getLastName());
        User user = userService.getUserById(userDTO.getId());
        return createAuthResponse(user);
    }

    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userService.getUserByEmail(request.getEmail());
        userService.updateLastLogin(user.getId());
        return createAuthResponse(user);
    }

    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtProvider.validateToken(refreshToken)) {
            throw new BadRequestException("Invalid refresh token");
        }

        String email = jwtProvider.getEmailFromToken(refreshToken);
        User user = userService.getUserByEmail(email);
        return createAuthResponse(user);
    }

    public void logout() {
        SecurityContextHolder.clearContext();
    }

    private AuthResponse createAuthResponse(User user) {
        String accessToken = jwtProvider.generateAccessToken(user.getEmail());
        String refreshToken = jwtProvider.generateRefreshToken(user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtProvider.getExpirationTime())
                .user(userService.convertToDTO(user))
                .build();
    }
}