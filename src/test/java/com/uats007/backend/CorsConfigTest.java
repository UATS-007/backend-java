package com.uats007.backend;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.HttpHeaders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "CORS_ALLOWED_ORIGIN=https://frontend.example")
@AutoConfigureMockMvc
class CorsConfigTest {

    private static final String FRONTEND = "https://frontend.example";

    @Autowired private MockMvc mockMvc;

    @Test
    void shouldAllowConfiguredOriginWithCredentials() throws Exception {
        mockMvc.perform(get("/health").header(ORIGIN, FRONTEND))
                .andExpect(status().isOk())
                .andExpect(header().string(ACCESS_CONTROL_ALLOW_ORIGIN, FRONTEND))
                .andExpect(header().string(ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
    }

    @Test
    void shouldRejectLocalhostWhenFrontendOriginIsOverridden() throws Exception {
        mockMvc.perform(get("/health").header(ORIGIN, "http://localhost:5173"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void shouldAllowPreflightWithAuthorizationHeader() throws Exception {
        mockMvc.perform(
                        options("/health")
                                .header(ORIGIN, FRONTEND)
                                .header(ACCESS_CONTROL_REQUEST_METHOD, "GET")
                                .header(ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(ACCESS_CONTROL_ALLOW_ORIGIN, FRONTEND))
                .andExpect(header().string(ACCESS_CONTROL_ALLOW_METHODS, containsString("GET")))
                .andExpect(header().string(ACCESS_CONTROL_ALLOW_HEADERS, "Authorization"));
    }
}
