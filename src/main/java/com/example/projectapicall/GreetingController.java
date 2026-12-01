package com.example.projectapicall;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class GreetingController {

    private static final Logger logger = LoggerFactory.getLogger(GreetingController.class);

    private final RestClient restClient;

    public GreetingController(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @GetMapping("/api/holidays/{year}/{countryCode}")
    public Holiday[] holidays(@PathVariable int year, @PathVariable String countryCode) {
        try {
            Holiday[] holidays = restClient.get()
                    .uri("https://date.nager.at/api/v3/PublicHolidays/{year}/{countryCode}", year, countryCode)
                    .retrieve()
                    .body(Holiday[].class);

            if (holidays == null) {
                logger.error("Nager.Date returned an empty response for year {} and country code {}", year, countryCode);
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Holiday provider returned an empty response");
            }

            return holidays;
        } catch (RestClientResponseException exception) {
            logger.error("Nager.Date returned HTTP {} for year {} and country code {}",
                    exception.getStatusCode().value(), year, countryCode);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Holiday provider returned an error", exception);
        } catch (ResourceAccessException exception) {
            logger.error("Unable to reach Nager.Date for year {} and country code {}", year, countryCode, exception);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Holiday provider is unavailable", exception);
        } catch (RestClientException exception) {
            logger.error("Failed to process Nager.Date response for year {} and country code {}",
                    year, countryCode, exception);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Holiday provider returned an invalid response", exception);
        }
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
