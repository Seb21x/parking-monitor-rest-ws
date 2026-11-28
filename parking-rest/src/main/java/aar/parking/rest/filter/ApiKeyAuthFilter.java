package aar.parking.rest.filter;

import aar.parking.rest.config.AppConfig;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

@Provider
@PreMatching
public class ApiKeyAuthFilter implements ContainerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        // Allow CORS preflight requests
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            return;
        }

        String providedKey = requestContext.getHeaderString(API_KEY_HEADER);
        String expectedKey = AppConfig.getApiKey();

        if (providedKey == null || !expectedKey.equals(providedKey.trim())) {
            Response unauthorizedResponse = Response.status(Response.Status.UNAUTHORIZED)
                    .type(MediaType.APPLICATION_JSON)
                    .entity("{\"error\": \"Unauthorized: Missing or invalid application credential in header " + API_KEY_HEADER + "\"}")
                    .build();
            requestContext.abortWith(unauthorizedResponse);
        }
    }
}
