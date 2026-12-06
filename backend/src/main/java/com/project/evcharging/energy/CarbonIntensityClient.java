package com.project.evcharging.energy;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

@Component
public class CarbonIntensityClient {

    private static final String BASE_URL = "https://api.carbonintensity.org.uk/generation/";
    private static final DateTimeFormatter API_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'").withZone(ZoneOffset.UTC);

    private final RestClient restClient;

    public CarbonIntensityClient() {
        this.restClient = RestClient.create();
    }

    public List<CarbonApiResponse.GenerationInterval> fetchGenerationMix(Instant from, Instant to) {
        String fromFormatted = API_DATE_FORMATTER.format(from);
        String toFormatted = API_DATE_FORMATTER.format(to);
        URI uri = URI.create(BASE_URL + fromFormatted + "/" + toFormatted);

        CarbonApiResponse response = restClient.get()
                .uri(uri)
                .retrieve()
                .body(CarbonApiResponse.class);

        if (response == null || response.data() == null) {
            return Collections.emptyList();
        }
        return response.data();
    }
}