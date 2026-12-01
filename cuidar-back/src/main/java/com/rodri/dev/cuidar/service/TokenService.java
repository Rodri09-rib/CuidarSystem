package com.rodri.dev.cuidar.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.rodri.dev.cuidar.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;

    public String createToken(User user) {

        try {

            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.create()
                    .withIssuer("cuidar-api")
                    .withSubject(String.valueOf(user.getId()))
                    .withExpiresAt(generateExpirationTime())
                    .sign(algorithm);
        }
          catch (JWTCreationException ex) {
            throw new IllegalStateException("Error trying to create token: ", ex);
          }
    }
    public String validateToken(String token) {

        try {

            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.require(algorithm)
                    .withIssuer("cuidar-api")
                    .build()
                    .verify(token)
                    .getSubject();
        }
          catch (JWTVerificationException ex) {
            return null;
          }
    }

    private Instant generateExpirationTime() {
        return LocalDateTime.now()
                .plusMinutes(30)
                .atZone(ZoneId.of("America/Sao_Paulo"))
                .toInstant();
    }
}
