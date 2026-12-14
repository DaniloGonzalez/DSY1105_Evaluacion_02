package cl.duoc.mastermartini.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class MealDbProxyService {

    private static final ParameterizedTypeReference<Map<String, Object>> JSON_OBJECT =
            new ParameterizedTypeReference<>() { };

    private final RestClient restClient;

    public MealDbProxyService(
            @Value("${themealdb.base-url:https://www.themealdb.com}") String baseUrl
    ) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public Map<String, Object> searchByName(String name) {
        return get("/api/json/v1/1/search.php", "s", name);
    }

    public Map<String, Object> getCategories() {
        return get("/api/json/v1/1/categories.php", null, null);
    }

    public Map<String, Object> filterByCategory(String category) {
        return get("/api/json/v1/1/filter.php", "c", category);
    }

    public Map<String, Object> getRandomMeal() {
        return get("/api/json/v1/1/random.php", null, null);
    }

    public Map<String, Object> lookupById(String id) {
        return get("/api/json/v1/1/lookup.php", "i", id);
    }

    private Map<String, Object> get(String path, String queryName, String queryValue) {
        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path(path);
                        if (queryName != null) {
                            builder.queryParam(queryName, queryValue);
                        }
                        return builder.build();
                    })
                    .retrieve()
                    .body(JSON_OBJECT);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No fue posible consultar TheMealDB",
                    exception
            );
        }
    }
}
