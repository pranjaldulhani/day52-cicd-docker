package com.pranjal.day50;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerTest {
    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @Autowired ObjectMapper mapper;

    private static final String VALID = "{\"name\":\"Pen\",\"price\":10.5}";
    private static final String INVALID = "{\"name\":\"\",\"price\":-1}";

    private MockHttpServletRequestBuilder as(String user, MockHttpServletRequestBuilder req) {
        return req.header("Authorization", "Bearer " + jwt.generate(user))
                .contentType(MediaType.APPLICATION_JSON);
    }

    private long createItem() throws Exception {
        String body = mvc.perform(as("user", post("/api/items")).content(VALID))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("id").asLong();
    }

    @Test
    void createValidItem() throws Exception {
        mvc.perform(as("user", post("/api/items")).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Pen"))
                .andExpect(jsonPath("$.price").value(10.5));
    }

    @Test
    void createInvalidItem() throws Exception {
        mvc.perform(as("user", post("/api/items")).content(INVALID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Name is required"))
                .andExpect(jsonPath("$.errors.price").value("Price must be positive"));
    }

    @Test
    void readOneAndAll() throws Exception {
        long id = createItem();
        mvc.perform(as("user", get("/api/items/" + id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pen"));
        mvc.perform(as("user", get("/api/items")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNotEmpty());
    }

    @Test
    void updateValidItem() throws Exception {
        long id = createItem();
        mvc.perform(as("user", put("/api/items/" + id)).content("{\"name\":\"Book\",\"price\":99}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Book"))
                .andExpect(jsonPath("$.price").value(99.0));
    }

    @Test
    void updateInvalidOrMissingItem() throws Exception {
        long id = createItem();
        mvc.perform(as("user", put("/api/items/" + id)).content(INVALID))
                .andExpect(status().isBadRequest());
        mvc.perform(as("user", put("/api/items/9999")).content(VALID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Item not found: 9999"));
    }

    @Test
    void adminCanDelete() throws Exception {
        long id = createItem();
        mvc.perform(as("admin", delete("/api/items/" + id))).andExpect(status().isNoContent());
        mvc.perform(as("admin", get("/api/items/" + id))).andExpect(status().isNotFound());
    }

    @Test
    void deleteMissingItem() throws Exception {
        mvc.perform(as("admin", delete("/api/items/9999"))).andExpect(status().isNotFound());
    }

    @Test
    void userCannotDelete() throws Exception {
        long id = createItem();
        mvc.perform(as("user", delete("/api/items/" + id))).andExpect(status().isForbidden());
    }
}
