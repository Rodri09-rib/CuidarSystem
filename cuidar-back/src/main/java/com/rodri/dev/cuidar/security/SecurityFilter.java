package com.rodri.dev.cuidar.security;

import com.rodri.dev.cuidar.entity.AuthenticatedUser;
import com.rodri.dev.cuidar.repository.UserRepository;
import com.rodri.dev.cuidar.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UserRepository userRepository;

    public SecurityFilter(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        var token = recoverToken(request);

        if(token != null) {
            var subject = tokenService.validateToken(token);

            if(subject != null) {
                var user = userRepository.findById(Long.valueOf(subject)).orElse(null);

                if(user != null) {
                    var authUser = new AuthenticatedUser(user);

                    if(authUser != null) {
                        var authentication = new UsernamePasswordAuthenticationToken(authUser, null, authUser.getAuthorities());

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }
        }
        filterChain.doFilter(request, response);
    }


    public String recoverToken(HttpServletRequest request) {

        var authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;

        return authHeader.replace("Bearer ", "");

    }
}
