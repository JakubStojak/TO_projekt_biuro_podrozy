package pl.edu.agh.to.travelagency.controller;

import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.*;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.*;
import pl.edu.agh.to.travelagency.service.CsvService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("api")
public class ApiController {
    private final TravelAgencyRepository agencyRepo;
    private final PersonRepository personRepo;
    private final ClientRepository clientRepo;
    private final TravelServiceRepository serviceRepo;
    private final PriceListItemRepository priceRepo;
    private final ContractRepository contractRepo;
    private final PaymentDueRepository paymentRepo;
    private final CsvService csvService;

    public ApiController(TravelAgencyRepository agencyRepo, PersonRepository personRepo, ClientRepository clientRepo,
                         TravelServiceRepository serviceRepo, PriceListItemRepository priceRepo,
                         ContractRepository contractRepo, PaymentDueRepository paymentRepo, CsvService csvService) {
        this.agencyRepo = agencyRepo;
        this.personRepo = personRepo;
        this.clientRepo = clientRepo;
        this.serviceRepo = serviceRepo;
        this.priceRepo = priceRepo;
        this.contractRepo = contractRepo;
        this.paymentRepo = paymentRepo;
        this.csvService = csvService;
    }

    @GetMapping("agencies")
    public List<AgencyDto> getAgencies() {
        return agencyRepo.findAll().stream()
                .map(a -> new AgencyDto(a.getId(), a.getTaxId(), a.getName(), a.getEmail(), a.getPhone(), a.getAddress()))
                .toList();
    }

    @PostMapping("agencies")
    public AgencyDto addAgency(@RequestBody TravelAgency a) {
        TravelAgency saved = agencyRepo.save(a);
        return new AgencyDto(saved.getId(), saved.getTaxId(), saved.getName(), saved.getEmail(), saved.getPhone(), saved.getAddress());
    }

    @DeleteMapping("agencies/{id}") public void delAgency(@PathVariable UUID id) { agencyRepo.deleteById(id); }

    @GetMapping("persons")
    public List<PersonDto> getPersons() {
        return personRepo.findAll().stream()
                .map(p -> new PersonDto(p.getId(), p.getPersonalId(), p.getFirstName(), p.getLastName(), p.getDateOfBirth()))
                .toList();
    }

    @PostMapping("persons")
    public PersonDto addPerson(@RequestBody Person p) {
        Person saved = personRepo.save(p);
        return new PersonDto(saved.getId(), saved.getPersonalId(), saved.getFirstName(), saved.getLastName(), saved.getDateOfBirth());
    }

    @DeleteMapping("persons/{id}") public void delPerson(@PathVariable UUID id) { personRepo.deleteById(id); }

    @Transactional
    @GetMapping("clients")
    public List<ClientDto> getClients() {
        return clientRepo.findAll().stream()
                .map(c -> new ClientDto(c.getId(), c.getPerson().getFullName(), c.getEmail(), c.getPhone(), c.getAddress()))
                .toList();
    }

    @DeleteMapping("clients/{id}") public void delClient(@PathVariable UUID id) { clientRepo.deleteById(id); }

    @GetMapping("services") public List<TravelService> getServices() { return serviceRepo.findAll(); }
    @PostMapping("services") public TravelService addService(@RequestBody TravelService s) { return serviceRepo.save(s); }
    @DeleteMapping("services/{id}") public void delService(@PathVariable UUID id) { serviceRepo.deleteById(id); }

    @Transactional
    @GetMapping("prices")
    public List<PriceDto> getPrices() {
        return priceRepo.findAll().stream()
                .map(p -> new PriceDto(
                        p.getId(),
                        p.getTravelAgency().getName(),
                        p.getService() != null ? p.getService().getName() : null,
                        p.getVacationType(),
                        p.getUnitPrice(),
                        p.isIncludedInPackage()
                )).toList();
    }

    @Transactional
    @GetMapping("payments")
    public List<PaymentDto> getPayments() {
        return paymentRepo.findAll().stream()
                .map(p -> new PaymentDto(
                        p.getId(),
                        p.getContract().getContractNumber(),
                        p.getTotalAmount(),
                        p.getPaidAmount(),
                        p.getDueDate(),
                        p.getPaymentStatus()
                )).toList();
    }

    @Transactional
    @GetMapping("contracts")
    public List<ContractOutputDto> getContractsOutput() {
        return contractRepo.findAll().stream().map(c -> new ContractOutputDto(
                c.getContractNumber(),
                c.getVacation().getVacationType(),
                c.getClient().getPerson().getFullName(),
                c.getParticipants().stream().map(Person::getFullName).toList(),
                c.getPaymentDue() != null ? c.getPaymentDue().getTotalAmount() : BigDecimal.ZERO
        )).toList();
    }

    @DeleteMapping("contracts/{id}") public void delContract(@PathVariable UUID id) { contractRepo.deleteById(id); }

    @PostMapping("csv/export") public String exportCsv(@RequestParam(defaultValue = "csv_data") String dir) throws IOException {
        csvService.exportAll(dir);
        return "OK";
    }

    @PostMapping("csv/import") public String importCsv(@RequestParam(defaultValue = "csv_data") String dir) throws IOException {
        csvService.importAll(dir);
        return "OK";
    }

    record AgencyDto(UUID id, String taxId, String name, String email, String phone, String address) {}
    record PersonDto(UUID id, String personalId, String firstName, String lastName, LocalDate dateOfBirth) {}
    record ClientDto(UUID id, String fullName, String email, String phone, String address) {}
    record PriceDto(UUID id, String agency, String service, VacationType type, BigDecimal price, boolean includedInPackage) {}
    record PaymentDto(UUID id, String contractNumber, BigDecimal totalAmount, BigDecimal paidAmount, LocalDate dueDate, String status) {}
    record ContractOutputDto(String contractNumber, VacationType vacationType, String client, List<String> participants, BigDecimal totalAmount) {}
}