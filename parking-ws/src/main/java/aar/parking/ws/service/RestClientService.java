package aar.parking.ws.service;

import aar.parking.ws.config.AppConfig;
import aar.parking.ws.domain.ParkingDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.List;

public class RestClientService {
    private static final RestClientService INSTANCE = new RestClientService();

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private RestClientService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public static RestClientService getInstance() {
        return INSTANCE;
    }

    /**
     * Requirement 3.3: Queries REST service with preconfigured token header.
     * The token is kept strictly on the backend and never exposed to clients.
     */
    public List<ParkingDTO> fetchAllParkings() {
        try {
            String baseUrl = AppConfig.getRestApiUrl();
            if (baseUrl.endsWith("/")) {
                baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
            }
            URI uri = URI.create(baseUrl + "/parkings");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(4))
                    .header("Accept", "application/json")
                    .header("X-API-Key", AppConfig.getRestApiKey())
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), new TypeReference<List<ParkingDTO>>() {});
            } else {
                System.err.println("[RestClientService] REST API error: Status " + response.statusCode() + " - " + response.body());
            }
        } catch (Exception e) {
            System.err.println("[RestClientService] Failed to query REST service: " + e.getMessage());
        }
        return Collections.emptyList();
    }
}
