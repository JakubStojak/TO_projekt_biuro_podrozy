package pl.edu.agh.to.travelagency.frontend.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.security.UserRole;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.ServiceProvider;
import pl.edu.agh.to.travelagency.model.TravelService;

import java.util.List;
import java.util.UUID;

public class ApiClient {
    private final RestClient restClient;

    private final UserDto user;

    public ApiClient() {
        this(new UserDto(UserRole.OFFICE, null, "Biuro", true));
    }

    public ApiClient(UserDto user) {
        this.user = user;
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://localhost:8080/api")
                .defaultHeader("X-User-Role", user.role().name());
        if (user.provider() != null) {
            builder.defaultHeader("X-Provider", user.provider().name());
        }
        this.restClient = builder.build();
    }

    public boolean canEdit() {
        return user.canEdit();
    }

    public UserDto getUser() {
        return user;
    }

    public List<AgencyDto> getAgencies(){
        return restClient.get()
                .uri("/agencies")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public AgencyDto addAgency(AgencyRequest agency){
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

    public PersonDto addPerson(PersonRequest person) {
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

    public List<TravelService> getServices() {
        return restClient.get()
                .uri("/services")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public TravelService addService(ServiceRequest service) {
        return restClient.post()
                .uri("/services")
                .body(service)
                .retrieve()
                .body(TravelService.class);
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

    public List<ContractOutputDto> getContracts() {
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

    public AgencyDto updateAgency(UUID id, AgencyRequest dto) {
        return restClient.put()
                .uri("/agencies/{id}", id)
                .body(dto)
                .retrieve()
                .body(AgencyDto.class);
    }

    public PersonDto updatePerson(UUID id, PersonRequest dto) {
        return restClient.put()
                .uri("/persons/{id}", id)
                .body(dto)
                .retrieve()
                .body(PersonDto.class);
    }

    public ClientDto updateClient(UUID id, ClientRequest dto) {
        return restClient.put()
                .uri("/clients/{id}", id)
                .body(dto)
                .retrieve()
                .body(ClientDto.class);
    }

    public ClientDto addClient(ClientRequest dto) {
        return restClient.post()
                .uri("/clients")
                .body(dto)
                .retrieve()
                .body(ClientDto.class);
    }

    public TravelService updateService(UUID id, ServiceRequest dto) {
        return restClient.put()
                .uri("/services/{id}", id)
                .body(dto)
                .retrieve()
                .body(TravelService.class);
    }

    public VacationDto updateVacation(UUID id, VacationRequest dto) {
        return restClient.put()
                .uri("/vacations/{id}", id)
                .body(dto)
                .retrieve()
                .body(VacationDto.class);
    }

    public VacationDto addVacation(VacationRequest dto) {
        return restClient.post()
                .uri("/vacations")
                .body(dto)
                .retrieve()
                .body(VacationDto.class);
    }

    public void deleteVacation(UUID id) {
        restClient.delete()
                .uri("/vacations/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }

    public PriceDetailsDto updatePrice(UUID id, PriceRequest dto) {
        return restClient.put()
                .uri("/prices/{id}", id)
                .body(dto)
                .retrieve()
                .body(PriceDetailsDto.class);
    }

    public PriceDetailsDto addPrice(PriceRequest dto) {
        return restClient.post()
                .uri("/prices")
                .body(dto)
                .retrieve()
                .body(PriceDetailsDto.class);
    }

    public void deletePrice(UUID id) {
        restClient.delete()
                .uri("/prices/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }

    public List<VacationDto> getVacations() {
        return restClient.get()
                .uri("/vacations")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<PriceDetailsDto> getPriceDetails() {
        return restClient.get()
                .uri("/prices/details")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<ContractSummaryDto> getContractSummaries() {
        return restClient.get()
                .uri("/contracts/summary")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public ContractSummaryDto addContract(ContractRequest dto) {
        return restClient.post()
                .uri("/contracts")
                .body(dto)
                .retrieve()
                .body(ContractSummaryDto.class);
    }

    public ContractSummaryDto updateContract(UUID id, ContractUpdateRequest dto) {
        return restClient.put()
                .uri("/contracts/{id}", id)
                .body(dto)
                .retrieve()
                .body(ContractSummaryDto.class);
    }

    public void deleteContract(UUID id) {
        restClient.delete()
                .uri("/contracts/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }

    public ContractDetailsDto getContractDetails(UUID id) {
        return restClient.get()
                .uri("/contracts/{id}", id)
                .retrieve()
                .body(ContractDetailsDto.class);
    }

    public List<AvailableServiceDto> getAvailableServices(UUID id) {
        return restClient.get()
                .uri("/contracts/{id}/available-services", id)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public ContractDetailsDto orderService(UUID id, ServiceOrderRequest dto) {
        return restClient.post()
                .uri("/contracts/{id}/services", id)
                .body(dto)
                .retrieve()
                .body(ContractDetailsDto.class);
    }

    public ContractDetailsDto cancelService(UUID id, UUID itemId) {
        return restClient.delete()
                .uri("/contracts/{id}/services/{itemId}", id, itemId)
                .retrieve()
                .body(ContractDetailsDto.class);
    }

    public List<AccountingEntryDto> getAccountingEntries() {
        return restClient.get()
                .uri("/accounting/payments")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public AccountingSummaryDto getAccountingSummary() {
        return restClient.get()
                .uri("/accounting/summary")
                .retrieve()
                .body(AccountingSummaryDto.class);
    }

    public List<PaymentRecordDto> getPaymentHistory(UUID id) {
        return restClient.get()
                .uri("/accounting/contracts/{id}/payments", id)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public AccountingEntryDto registerPayment(UUID id, PaymentRequest dto) {
        return restClient.post()
                .uri("/accounting/contracts/{id}/payments", id)
                .body(dto)
                .retrieve()
                .body(AccountingEntryDto.class);
    }

    public List<ProviderDto> getProviders() {
        return restClient.get()
                .uri("/providers")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<ProviderOrderDto> getProviderOrders(ServiceProvider provider) {
        return restClient.get()
                .uri("/providers/{provider}/orders", provider.name())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<ServiceOptionDto> getServiceOptions(VacationType type) {
        return restClient.get()
                .uri("/service-options?vacationType={type}", type.name())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<UserDto> getUsers() {
        return restClient.get()
                .uri("/session/users")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public UserDto getCurrentUser() {
        return restClient.get()
                .uri("/session")
                .retrieve()
                .body(UserDto.class);
    }
}
