package com.example.projectapicall;

import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GreetingControllerTest {

    private MockMvc mockMvc;
    private MockRestServiceServer upstreamServer;

    @BeforeEach
    void setUp() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        upstreamServer = MockRestServiceServer.bindTo(restClientBuilder).build();
        mockMvc = MockMvcBuilders.standaloneSetup(new GreetingController(restClientBuilder)).build();
    }

    @Test
    void holidaysReturnsThePublicApiResponseAsJson() throws Exception {
        upstreamServer.expect(requestTo(
        "https://date.nager.at/api/v3/PublicHolidays/2026/US"))
        .andRespond(withSuccess("""
        [{"date":"2026-01-01","localName":"New Year's Day","name":"New Year's Day","countryCode":"US","fixed":false,"global":true,"counties":null,"launchYear":null,"types":["Public"]}]
        """, MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/holidays/2026/US"))
        .andExpect(status().isOk())
        .andExpect(content().json("""
        [{"date":"2026-01-01","localName":"New Year's Day","name":"New Year's Day","countryCode":"US","fixed":false,"global":true,"counties":null,"launchYear":null,"types":["Public"]}]
        """));

        upstreamServer.verify();
    }

    @Test
    void upstreamServerErrorReturnsBadGateway() throws Exception {
        upstreamServer.expect(requestTo(
                "https://date.nager.at/api/v3/PublicHolidays/2026/US"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        mockMvc.perform(get("/api/holidays/2026/US")).andExpect(status().isBadGateway());

        upstreamServer.verify();
    }

    @Test
    void upstreamConnectionErrorReturnsServiceUnavailable() throws Exception {
        upstreamServer.expect(requestTo(
                "https://date.nager.at/api/v3/PublicHolidays/2026/US"))
                .andRespond(withException(new IOException("connection refused")));

        mockMvc.perform(get("/api/holidays/2026/US"))
                .andExpect(status().isServiceUnavailable());

        upstreamServer.verify();
    }

    @Test
    void emptyUpstreamResponseReturnsBadGateway() throws Exception {
        upstreamServer.expect(requestTo(
                "https://date.nager.at/api/v3/PublicHolidays/2026/US"))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/holidays/2026/US"))
                .andExpect(status().isBadGateway());

        upstreamServer.verify();
    }
}
