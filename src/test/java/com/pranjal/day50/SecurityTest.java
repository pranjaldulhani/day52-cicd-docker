package com.pranjal.day50;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {
    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @Value("${app.jwt.secret}") String secret;

    private void expectUnauthorized(String header) throws Exception {
        mvc.perform(get("/api/items").header("Authorization", header))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void noToken() throws Exception {
        mvc.perform(get("/api/items")).andExpect(status().isUnauthorized());
    }

    @Test
    void badTokens() throws Exception {
        expectUnauthorized("Basic abc");
        expectUnauthorized("Bearer not-a-token");
        expectUnauthorized("Bearer " + new JwtService(secret, -1000).generate("user"));
        expectUnauthorized("Bearer " + new JwtService("x".repeat(40), 60000).generate("user"));
        expectUnauthorized("Bearer " + jwt.generate("ghost"));
    }

    @Test
    void loginReturnsToken() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"user\",\"password\":\"user123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void wrongPassword() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"user\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }
}
