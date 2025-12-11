package com.rupesh.configuration;


import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;

import static com.rupesh.configuration.JWT_CONSTANT.SECRET_KEY;

@Service
public class JwtProvider extends OncePerRequestFilter {
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response) {
        String jwt = request.getHeader("Authorization");
    }
}
//    --------GENERATE TOKEN-----------





