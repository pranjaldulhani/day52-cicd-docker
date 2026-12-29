package com.pranjal.day50;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AuthController {
    public record Login(String username, String password) {}

    private final AuthenticationManager manager;
    private final JwtService jwt;

    public AuthController(AuthenticationManager manager, JwtService jwt) {
        this.manager = manager;
        this.jwt = jwt;
    }

    @PostMapping("/auth/login")
    public Map<String, String> login(@RequestBody Login login) {
        manager.authenticate(new UsernamePasswordAuthenticationToken(login.username(), login.password()));
        return Map.of("token", jwt.generate(login.username()));
    }
}
