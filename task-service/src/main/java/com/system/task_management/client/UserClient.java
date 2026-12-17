package com.system.task_management.client;

import com.system.task_management.exception.ServiceUnavailableException;
import com.system.task_management.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class UserClient {
    private final RestClient restClient;

    public UserClient(RestClient.Builder builder ,
                      @Value("${user-service.url}") String baseUrl){
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);
        this.restClient = builder.baseUrl(baseUrl).requestFactory(factory).build();
    }

    public UserInfo getUserById(Long id) {
        String auth = currentAuthHeader();
        String authHeader = null;

        if (auth != null && !auth.isBlank()) {
            String tokenPart = auth.startsWith("Bearer ")
                    ? auth.substring(7).trim()
                    : auth.trim();
            if (!tokenPart.isEmpty()) {
                authHeader = "Bearer " + tokenPart;
            }
        }

        final String finalAuthHeader = authHeader;

        try {
            UserApiResponse response = restClient.get()
                    .uri("/api/users/userId/{id}", id)
                    .headers(h -> {
                        if (finalAuthHeader != null) {
                            h.set("Authorization", finalAuthHeader);
                        }
                    })
                    .retrieve()
                    .body(UserApiResponse.class);

            return response == null ? null : response.getData();
        } catch (HttpClientErrorException.NotFound e) {
            throw new UserNotFoundException("User not found with id " + id);
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException("User Service Unavailable");
        }
    }

    private String currentAuthHeader() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs == null ? null :attrs.getRequest().getHeader("Authorization");

    }


}
