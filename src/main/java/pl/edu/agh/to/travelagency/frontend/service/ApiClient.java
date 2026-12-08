package pl.edu.agh.to.travelagency.frontend.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;
import pl.edu.agh.to.travelagency.controller.ApiController;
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
                .body(new ParameterizedTypeReference<List<ContractDto>>() {});
    }
}
