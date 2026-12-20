package pl.edu.agh.to.travelagency.frontend.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import pl.edu.agh.to.travelagency.frontend.model.*;

import java.util.List;
import java.util.UUID;

public class ApiClient {
    private final RestClient restClient;

    public ApiClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8080/api")
                .build();
    }

    public List<AgencyDto> getAgencies(){
        return restClient.get()
                .uri("/agencies")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public AgencyDto addAgency(AgencyRequestDto agency){
        return restClient.post()
                .uri("/agencies")
                .body(agency)
                .retrieve()
                .body(AgencyDto.class);
    }

    public void deleteAgency(UUID id) {
        try {
            restClient.delete()
                    .uri("/agencies/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpServerErrorException e) {
            throw new IllegalStateException("Nie można usunąć tej agencji, ponieważ występuje w przynajmniej jednej umowie.");
        }
    }

    public List<PersonDto> getPersons() {
        return restClient.get()
                .uri("/persons")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public PersonDto addPerson(PersonRequestDto person) {
        return restClient.post()
                .uri("/persons")
                .body(person)
                .retrieve()
                .body(PersonDto.class);
    }

    public void deletePerson(UUID id) {
        try {
            restClient.delete()
                    .uri("/persons/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpServerErrorException e) {
            throw new IllegalStateException("Nie można usunąć tej osoby, ponieważ występuje w przynajmniej jednej umowie.");
        }
    }

    public List<ClientDto> getClients() {
        return restClient.get()
                .uri("/clients")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public void deleteClient(UUID id) {
        try {
            restClient.delete()
                    .uri("/clients/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpServerErrorException e) {
            throw new IllegalStateException("Nie można usunąć tego klienta, ponieważ ma zawartą przynajmniej jedną umowę.");
        }
    }

    public List<TravelServiceDto> getServices() {
        return restClient.get()
                .uri("/services")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public TravelServiceDto addService(TravelServiceDto service) {
        return restClient.post()
                .uri("/services")
                .body(service)
                .retrieve()
                .body(TravelServiceDto.class);
    }

    public void deleteService(UUID id) {
        try {
            restClient.delete()
                    .uri("/services/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpServerErrorException e) {
            throw new IllegalStateException("Nie można usunąć tej usługi, ponieważ jest wykorzystywana przez przynajmniej jedną umowę.");
        }
    }

    public List<PriceDto> getPrices() {
        return restClient.get()
                .uri("/prices")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<PaymentDto> getPayments() {
        return restClient.get()
                .uri("/payments")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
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
