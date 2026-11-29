package io.ziplink.url_shortener.api;

import io.ziplink.url_shortener.service.UrlService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UrlControllerTest {
    @Mock
    private UrlService urlService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UrlController(urlService)).build();
    }

    @Test
    void createReturnsCreatedShortUrl() throws Exception {
        when(urlService.create("https://example.com/path")).thenReturn("1");

        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"https://example.com/path\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/1"))
                .andExpect(jsonPath("$.shortCode").value("1"))
                .andExpect(jsonPath("$.shortUrl").value("http://localhost/1"));
    }

    @Test
    void redirectReturnsFoundWithDestinationLocation() throws Exception {
        when(urlService.resolve("1")).thenReturn("https://example.com/path");

        mockMvc.perform(get("/1"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com/path"));
    }
}
