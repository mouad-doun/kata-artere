package com.kata.artere.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.kata.artere.tools.CacheManager;

@WebMvcTest(CacheController.class)
public class CacheControllerE2ETest {
	
	@Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        // On vide le cache avant de lancer les tests
        CacheManager.clear();
    }

    @Test
    void addCache_shouldReturnCreated() throws Exception {
        mockMvc.perform(post("/cache/testKey")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"testValue\""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/cache/testKey"));
    }

    @Test
    void getCacheByKey_shouldReturnValue() throws Exception {
        // Pre-insert into cache
        mockMvc.perform(post("/cache/testGet")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"getValue\""))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/cache/testGet"))
                .andExpect(status().isOk())
                .andExpect(content().string("getValue"));
    }

    @Test
    void getAllCache_shouldReturnAllValues() throws Exception {
        mockMvc.perform(post("/cache/key1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"value1\""))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/cache/key2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"value2\""))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/cache"))
                .andExpect(status().isOk())
                .andExpect(content().json("[\"value1\", \"value2\"]"));
    }

    @Test
    void updateCache_shouldReturnNoContent() throws Exception {
        // Insert first
        mockMvc.perform(post("/cache/testUpdate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"initialValue\""))
                .andExpect(status().isCreated());

        // Update it
        mockMvc.perform(put("/cache/testUpdate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"updatedValue\""))
                .andExpect(status().isNoContent());

        // Verify update
        mockMvc.perform(get("/cache/testUpdate"))
                .andExpect(status().isOk())
                .andExpect(content().string("updatedValue"));
    }

    @Test
    void deleteCache_shouldReturnNoContent() throws Exception {
        // Insert first
        mockMvc.perform(post("/cache/testDelete")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"toDelete\""))
                .andExpect(status().isCreated());

        // Delete
        mockMvc.perform(delete("/cache/testDelete"))
                .andExpect(status().isNoContent());

        // Verify deletion (returns null)
        mockMvc.perform(get("/cache/testDelete"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void updateNonExistentKey_shouldReturnNotFound() throws Exception {
        mockMvc.perform(put("/cache/nonExistent")
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"value\""))
                .andExpect(status().isNotFound());
    }
}
