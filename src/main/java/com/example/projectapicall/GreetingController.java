package com.example.projectapicall;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class GreetingController {

    private final RestClient restClient;

    public GreetingController(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @GetMapping("/api/holidays/{year}/{countryCode}")
    public Holiday[] holidays(@PathVariable int year, @PathVariable String countryCode) {
        return restClient.get()
                .uri("https://date.nager.at/api/v3/PublicHolidays/{year}/{countryCode}", year, countryCode)
                .retrieve()
                .body(Holiday[].class);
    }

    public record Holiday (
        String date, 
        String localName,
        String name, 
        String countryCode, 
        boolean fixed, 
        boolean global, 
        List<String> counties, 
        Integer launchYear, 
        List<String> types) 
        {    }
}
