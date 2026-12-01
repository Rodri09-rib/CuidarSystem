package com.rodri.dev.cuidar.service;

import com.rodri.dev.cuidar.dto.LoginRequestDto;
import com.rodri.dev.cuidar.dto.UserDto;
import com.rodri.dev.cuidar.entity.AuthenticatedUser;
import com.rodri.dev.cuidar.entity.User;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthService(AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    public UserDto login(LoginRequestDto loginRequestDto) {
        String email = normalizeEmail(loginRequestDto.email());
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, loginRequestDto.password())
        );

        User user = ((AuthenticatedUser) authentication.getPrincipal()).getUser();
        String token = tokenService.createToken(user);

        return new UserDto(user, token);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
