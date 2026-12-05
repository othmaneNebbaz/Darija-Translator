package com.darija.translator.controller;

import com.darija.translator.client.LlmClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TranslatorControllerTest {

    private static final String BASIC_AUTH = "Basic " + Base64.getEncoder()
            .encodeToString("admin:darija123".getBytes(StandardCharsets.UTF_8));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LlmClient llmClient;

    @Test
    void returnsUnauthorizedWithoutCredentials() throws Exception {
        mockMvc.perform(post("/api/translate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Bonjour\",\"sourceLanguage\":\"fr\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void returnsBadRequestWhenTextIsBlank() throws Exception {
        mockMvc.perform(post("/api/translate")
                        .header("Authorization", BASIC_AUTH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"   \",\"sourceLanguage\":\"fr\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void translatesTextWhenAuthenticated() throws Exception {
        when(llmClient.getModelName()).thenReturn("gemini-3.5-flash-lite");
        when(llmClient.generateContent(anyString())).thenReturn("السلام عليكم");

        mockMvc.perform(post("/api/translate")
                        .header("Authorization", BASIC_AUTH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Bonjour\",\"sourceLanguage\":\"fr\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalText").value("Bonjour"))
                .andExpect(jsonPath("$.sourceLanguage").value("fr"))
                .andExpect(jsonPath("$.darijaTranslation").value("السلام عليكم"))
                .andExpect(jsonPath("$.model").value("gemini-3.5-flash-lite"));
    }

    @Test
    void allowsCorsPreflightFromChromeExtension() throws Exception {
        mockMvc.perform(options("/api/translate")
                        .header("Origin", "chrome-extension://abcdefghijklmnopqrstuvwxyzabcdef")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin",
                        "chrome-extension://abcdefghijklmnopqrstuvwxyzabcdef"));
    }
}
