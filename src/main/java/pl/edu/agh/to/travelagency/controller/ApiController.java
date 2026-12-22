package pl.edu.agh.to.travelagency.controller;

import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.*;
import pl.edu.agh.to.travelagency.repository.*;
import pl.edu.agh.to.travelagency.service.CsvService;
import pl.edu.agh.to.travelagency.service.DtoMapper;

import java.io.IOException;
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
        return agencyRepo.findAll().stream().map(DtoMapper::toDto).toList();
    }

    @PostMapping("agencies")
    public AgencyDto addAgency(@RequestBody TravelAgency a) {
        return DtoMapper.toDto(agencyRepo.save(a));
    }

    @DeleteMapping("agencies/{id}") public void delAgency(@PathVariable UUID id) { agencyRepo.deleteById(id); }

    @GetMapping("persons")
    public List<PersonDto> getPersons() {
        return personRepo.findAll().stream().map(DtoMapper::toDto).toList();
    }

    @PostMapping("persons")
    public PersonDto addPerson(@RequestBody Person p) {
        return DtoMapper.toDto(personRepo.save(p));
    }

    @DeleteMapping("persons/{id}") public void delPerson(@PathVariable UUID id) { personRepo.deleteById(id); }

    @Transactional
    @GetMapping("clients")
    public List<ClientDto> getClients() {
        return clientRepo.findAll().stream().map(DtoMapper::toDto).toList();
    }

    @DeleteMapping("clients/{id}") public void delClient(@PathVariable UUID id) { clientRepo.deleteById(id); }

    @GetMapping("services") public List<TravelService> getServices() { return serviceRepo.findAll(); }
    @PostMapping("services") public TravelService addService(@RequestBody TravelService s) { return serviceRepo.save(s); }
    @DeleteMapping("services/{id}") public void delService(@PathVariable UUID id) { serviceRepo.deleteById(id); }

    @Transactional
    @GetMapping("prices")
    public List<PriceDto> getPrices() {
        return priceRepo.findAll().stream().map(DtoMapper::toPrice).toList();
    }

    @Transactional
    @GetMapping("payments")
    public List<PaymentDto> getPayments() {
        return paymentRepo.findAll().stream().map(DtoMapper::toPayment).toList();
    }

    @Transactional
    @GetMapping("contracts")
    public List<ContractOutputDto> getContractsOutput() {
        return contractRepo.findAll().stream().map(DtoMapper::toOutput).toList();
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
}