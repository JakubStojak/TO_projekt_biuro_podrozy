package pl.edu.agh.to.travelagency.frontend.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;
import pl.edu.agh.to.travelagency.frontend.model.ContractDto;

import java.util.List;

public class ApiClient {
    private final RestClient restClient;

    public ApiClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8080/api")
                .build();
    }

    public List<ContractDto> getContracts() {
        return restClient.get()
                .uri("/contracts")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public String exportCsv() {
        return restClient.post()
                .uri("/csv/export")
                .retrieve()
                .body(String.class);
    }

    public String importCsv() {
        return restClient.post()
                .uri("/csv/import")
                .retrieve()
                .body(String.class);
    }
}
